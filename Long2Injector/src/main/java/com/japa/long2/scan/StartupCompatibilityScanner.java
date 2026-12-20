package com.japa.long2.scan;

import com.japa.long2.Long2Injector;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Read-only class-file scanner. It identifies init-like methods and records
 * long-valued evidence; it deliberately does not rewrite third-party bytecode.
 */
public final class StartupCompatibilityScanner {
    private static final int MAX_CLASSES_PER_MOD = 100_000;
    private static final int MAX_CLASS_BYTES = 8 * 1024 * 1024;
    private static final String CLASS_OPT_IN = "Lcom/japa/long2/compat/Long2Compatible;";
    private static final String FIELD_OPT_IN = "Lcom/japa/long2/compat/Long2Field;";
    private static volatile ScanReport lastReport = new ScanReport(0, 0, List.of(), List.of());

    private StartupCompatibilityScanner() {}

    public static ScanReport lastReport() {
        return lastReport;
    }

    public static ScanReport scanInstalledMods() {
        List<ScanReport.Finding> findings = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        AtomicInteger classCount = new AtomicInteger();
        Set<Path> seenPaths = new HashSet<>();
        int modCount = 0;

        for (IModFileInfo info : ModList.get().getModFiles()) {
            IModFile modFile = info.getFile();
            Path path = modFile.getFilePath();
            if (path == null || !seenPaths.add(path)) continue;

            String modId = info.getMods().stream()
                    .map(IModInfo::getModId)
                    .sorted()
                    .reduce((left, right) -> left + "," + right)
                    .orElse(modFile.getFileName());
            modCount++;

            try {
                if (Files.isDirectory(path)) {
                    scanDirectory(path, modId, findings, errors, classCount);
                } else {
                    scanJar(path, modId, findings, errors, classCount);
                }
            } catch (Exception ex) {
                errors.add(modId + ": " + ex.getClass().getSimpleName() + ": " + safeMessage(ex));
            }
        }

        findings.sort(Comparator.comparing(ScanReport.Finding::modId)
                .thenComparing(ScanReport.Finding::className)
                .thenComparing(ScanReport.Finding::methodName));
        ScanReport report = new ScanReport(classCount.get(), modCount, findings, errors);
        lastReport = report;
        writeReport(report);

        Long2Injector.LOGGER.info(
                "Long² scan finished: {} mod files, {} classes, {} init methods, {} numeric candidates, {} errors",
                modCount, classCount.get(), report.initMethods(), report.numericCandidates(), errors.size());
        return report;
    }

    private static void scanJar(Path path, String modId, List<ScanReport.Finding> findings,
                                List<String> errors, AtomicInteger classCount) throws IOException {
        try (ZipFile zip = new ZipFile(path.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            int visited = 0;
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".class") ||
                        entry.getName().equals("module-info.class")) continue;
                if (++visited > MAX_CLASSES_PER_MOD) {
                    errors.add(modId + ": scan stopped at class limit " + MAX_CLASSES_PER_MOD);
                    break;
                }
                if (entry.getSize() > MAX_CLASS_BYTES) {
                    errors.add(modId + ":" + entry.getName() + ": class exceeds byte limit");
                    continue;
                }
                try (InputStream input = zip.getInputStream(entry)) {
                    analyze(readLimited(input), modId, findings);
                    classCount.incrementAndGet();
                } catch (Exception ex) {
                    errors.add(modId + ":" + entry.getName() + ": " + ex.getClass().getSimpleName());
                }
            }
        }
    }

    private static void scanDirectory(Path root, String modId, List<ScanReport.Finding> findings,
                                      List<String> errors, AtomicInteger classCount) throws IOException {
        try (var stream = Files.walk(root)) {
            var iterator = stream.filter(path -> path.toString().endsWith(".class") &&
                    !path.getFileName().toString().equals("module-info.class")).iterator();
            int visited = 0;
            while (iterator.hasNext()) {
                Path path = iterator.next();
                if (++visited > MAX_CLASSES_PER_MOD) {
                    errors.add(modId + ": scan stopped at class limit " + MAX_CLASSES_PER_MOD);
                    break;
                }
                try {
                    if (Files.size(path) > MAX_CLASS_BYTES) {
                        errors.add(modId + ":" + root.relativize(path) + ": class exceeds byte limit");
                        continue;
                    }
                    try (InputStream input = Files.newInputStream(path)) {
                        analyze(readLimited(input), modId, findings);
                        classCount.incrementAndGet();
                    }
                } catch (Exception ex) {
                    errors.add(modId + ":" + root.relativize(path) + ": " + ex.getClass().getSimpleName());
                }
            }
        }
    }

    private static byte[] readLimited(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            total += read;
            if (total > MAX_CLASS_BYTES) throw new IOException("class exceeds byte limit");
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }

    private static void analyze(byte[] bytes, String modId, List<ScanReport.Finding> findings) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        boolean annotated = hasAnnotation(node.visibleAnnotations, CLASS_OPT_IN) ||
                hasAnnotation(node.invisibleAnnotations, CLASS_OPT_IN);

        int classLongFields = 0;
        List<String> fieldNames = new ArrayList<>();
        if (node.fields != null) {
            for (FieldNode field : node.fields) {
                if (!"J".equals(field.desc)) continue;
                classLongFields++;
                fieldNames.add(field.name);
                annotated |= hasAnnotation(field.visibleAnnotations, FIELD_OPT_IN) ||
                        hasAnnotation(field.invisibleAnnotations, FIELD_OPT_IN);
            }
        }

        if (node.methods == null) return;
        for (MethodNode method : node.methods) {
            if (!method.name.toLowerCase(Locale.ROOT).contains("init")) continue;

            int arithmeticOps = 0;
            int longFieldRefs = 0;
            int signatureLongs = 0;
            Set<String> touchedFields = new LinkedHashSet<>();
            Type methodType = Type.getMethodType(method.desc);
            for (Type argument : methodType.getArgumentTypes()) {
                if (argument.getSort() == Type.LONG) signatureLongs++;
            }
            if (methodType.getReturnType().getSort() == Type.LONG) signatureLongs++;

            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                int opcode = instruction.getOpcode();
                if (opcode == Opcodes.LADD || opcode == Opcodes.LSUB || opcode == Opcodes.LMUL ||
                        opcode == Opcodes.LDIV || opcode == Opcodes.LREM || opcode == Opcodes.LSHL ||
                        opcode == Opcodes.LSHR || opcode == Opcodes.LUSHR || opcode == Opcodes.LAND ||
                        opcode == Opcodes.LOR || opcode == Opcodes.LXOR || opcode == Opcodes.LNEG ||
                        opcode == Opcodes.LCMP) {
                    arithmeticOps++;
                }
                if (instruction instanceof FieldInsnNode field && "J".equals(field.desc)) {
                    longFieldRefs++;
                    touchedFields.add(field.owner.replace('/', '.') + "#" + field.name);
                }
            }

            findings.add(new ScanReport.Finding(
                    modId,
                    node.name.replace('/', '.'),
                    method.name,
                    method.desc,
                    Math.max(classLongFields, longFieldRefs),
                    signatureLongs,
                    arithmeticOps,
                    annotated,
                    List.copyOf(touchedFields)));
        }
    }

    private static boolean hasAnnotation(List<AnnotationNode> annotations, String descriptor) {
        return annotations != null && annotations.stream().anyMatch(annotation -> descriptor.equals(annotation.desc));
    }

    private static String safeMessage(Exception exception) {
        return exception.getMessage() == null ? "(no message)" : exception.getMessage();
    }

    private static void writeReport(ScanReport report) {
        Path reportPath = Path.of("config", "long2injector-scan.txt");
        try {
            Files.createDirectories(reportPath.getParent());
            StringBuilder output = new StringBuilder()
                    .append("Long² Injector compatibility scan\n")
                    .append("Mod files: ").append(report.scannedMods()).append('\n')
                    .append("Classes: ").append(report.scannedClasses()).append('\n')
                    .append("Init-like methods: ").append(report.initMethods()).append('\n')
                    .append("Numeric candidates: ").append(report.numericCandidates()).append("\n\n");

            for (ScanReport.Finding finding : report.findings()) {
                output.append(finding.status()).append(" | ")
                        .append(finding.modId()).append(" | ")
                        .append(finding.className()).append("#")
                        .append(finding.methodName()).append(finding.descriptor())
                        .append(" | longFields=").append(finding.longFields())
                        .append(" | longSignatureValues=").append(finding.longSignatureValues())
                        .append(" | longArithmeticOps=").append(finding.longArithmeticOps())
                        .append(" | annotated=").append(finding.annotated())
                        .append(" | fieldRefs=").append(String.join(",", finding.fieldNames()))
                        .append('\n');
            }

            if (!report.errors().isEmpty()) {
                output.append("\nSCAN ERRORS\n");
                report.errors().forEach(error -> output.append(error).append('\n'));
            }
            Files.writeString(reportPath, output.toString());
        } catch (IOException exception) {
            Long2Injector.LOGGER.warn("Could not write Long² scan report", exception);
        }
    }
}
