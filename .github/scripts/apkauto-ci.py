#!/usr/bin/env python3
import json
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path.cwd().resolve()
SKIP = {'.git', '.gradle', '.idea', '.dart_tool', '.venv', 'venv', 'node_modules', 'build', 'dist', 'target', 'apkauto-output', 'apkauto-artifacts', 'apkauto-logs', '__pycache__'}
AGP = {(9, 4): '9.6.0', (9, 3): '9.5.0', (9, 2): '9.4.1', (9, 1): '9.3.1', (9, 0): '9.1.0', (8, 13): '8.13', (8, 12): '8.13', (8, 11): '8.13', (8, 10): '8.11.1', (8, 9): '8.11.1', (8, 8): '8.10.2', (8, 7): '8.9', (8, 6): '8.7', (8, 5): '8.7', (8, 4): '8.6', (8, 3): '8.4', (8, 2): '8.2', (8, 1): '8.0', (8, 0): '8.0', (7, 4): '7.5', (7, 3): '7.4', (7, 2): '7.3.3', (7, 1): '7.2', (7, 0): '7.0'}


def files():
    for base, dirs, names in os.walk(ROOT):
        dirs[:] = [d for d in dirs if d not in SKIP]
        for name in names:
            yield Path(base) / name


def rel(path):
    try:
        return str(path.relative_to(ROOT))
    except ValueError:
        return str(path)


def read(path):
    try:
        return path.read_text(encoding='utf-8', errors='ignore')
    except OSError:
        return ''


def gradle_roots(items):
    roots = {p.parent for p in items if p.name in {'settings.gradle', 'settings.gradle.kts', 'gradlew'}}
    if not roots:
        roots = {p.parent for p in items if p.name in {'build.gradle', 'build.gradle.kts'}}
    result = []
    for root in sorted(roots, key=lambda p: (len(p.parts), str(p))):
        if not any(root == parent or parent in root.parents for parent in result):
            result.append(root)
    return result


def gradle_version(root, items):
    text = '\n'.join(read(p) for p in items if p.name in {'settings.gradle', 'settings.gradle.kts', 'build.gradle', 'build.gradle.kts', 'libs.versions.toml'} and (p.parent == root or root in p.parents))
    patterns = [r'com\.android\.tools\.build:gradle:([0-9]+\.[0-9]+(?:\.[0-9]+)?)', r'com\.android\.(?:application|library)[^\n]{0,120}?version\s*[=( ]\s*[\'"]([0-9]+\.[0-9]+(?:\.[0-9]+)?)', r'(?:agp|androidGradlePlugin|com-android-application)\s*=\s*[\'"]([0-9]+\.[0-9]+(?:\.[0-9]+)?)']
    for pattern in patterns:
        match = re.search(pattern, text)
        if match:
            version = tuple(int(x) for x in match.group(1).split('.')[:2])
            return AGP.get(version, '8.13')
    return '8.13'


def frameworks(items):
    flutter, node = [], []
    for path in items:
        if path.name == 'pubspec.yaml' and re.search(r'(?m)^\s*flutter\s*:', read(path)):
            flutter.append(path.parent)
        if path.name != 'package.json':
            continue
        try:
            data = json.loads(read(path))
        except json.JSONDecodeError:
            continue
        deps = {k: v for group in ('dependencies', 'devDependencies') for k, v in (data.get(group) or {}).items()}
        siblings = {p.name for p in items if p.parent == path.parent}
        kind = 'expo' if 'expo' in deps else 'capacitor' if any(n.startswith('capacitor.config.') for n in siblings) or '@capacitor/android' in deps else 'cordova' if (path.parent / 'config.xml').exists() or 'cordova' in data else None
        if kind:
            node.append((path.parent, kind))
    return sorted(set(flutter)), sorted(set(node), key=lambda x: str(x[0]))


def source_roots(items, builds):
    sources = [p for p in items if p.suffix.lower() in {'.java', '.kt'} and not any(x.lower() in {'test', 'androidtest'} for x in p.parts)]
    roots = set()
    for manifest in (p for p in items if p.name == 'AndroidManifest.xml'):
        parts = manifest.parts
        root = manifest.parents[3] if len(parts) >= 5 and parts[-4:] == ('app', 'src', 'main', 'AndroidManifest.xml') else manifest.parents[2] if len(parts) >= 4 and parts[-3:] == ('src', 'main', 'AndroidManifest.xml') else manifest.parent
        has_sources = any(root == p.parent or root in p.parents for p in sources)
        covered = any(root == b or root in b.parents or b in root.parents for b in builds)
        if has_sources and not covered:
            roots.add(root)
    return sorted(roots, key=str)


def package_name(sources, manifest_text):
    match = re.search(r'\bpackage=[\'"]([A-Za-z_][\w.]*)[\'"]', manifest_text)
    if match:
        return match.group(1)
    for path in sources:
        match = re.search(r'(?m)^\s*package\s+([A-Za-z_][\w.]*)', read(path))
        if match:
            return match.group(1)
    return 'dev.apkauto.generated'


def scaffold(root, items):
    manifests = [p for p in items if p.name == 'AndroidManifest.xml' and root in p.parents]
    sources = [p for p in items if p.suffix.lower() in {'.java', '.kt'} and root in p.parents and not any(x.lower() in {'test', 'androidtest', 'build'} for x in p.parts)]
    if not manifests or not sources:
        return False
    manifest = manifests[0]
    main = root / 'app' / 'src' / 'main'
    main.mkdir(parents=True, exist_ok=True)
    target_manifest = main / 'AndroidManifest.xml'
    if manifest.resolve() != target_manifest.resolve():
        shutil.copy2(manifest, target_manifest)
    for source in sources:
        match = re.search(r'(?m)^\s*package\s+([A-Za-z_][\w.]*)', read(source))
        package_path = match.group(1).replace('.', '/') if match else ''
        target_dir = main / 'java' / package_path
        target_dir.mkdir(parents=True, exist_ok=True)
        target = target_dir / source.name
        if target.resolve() != source.resolve():
            shutil.copy2(source, target)
    for base, dirs, names in os.walk(root):
        dirs[:] = [d for d in dirs if d not in SKIP]
        for folder in ('res', 'assets'):
            if folder in dirs:
                src, dst = Path(base) / folder, main / folder
                if src.resolve() != dst.resolve():
                    shutil.copytree(src, dst, dirs_exist_ok=True)
    libs = [p for p in items if p.suffix.lower() == '.jar' and p.parent.name == 'libs' and root in p.parents]
    for lib in libs:
        dest = root / 'app' / 'libs' / lib.name
        dest.parent.mkdir(parents=True, exist_ok=True)
        if dest.resolve() != lib.resolve():
            shutil.copy2(lib, dest)
    manifest_text = read(manifest)
    package = package_name(sources, manifest_text)
    uses = re.search(r'<uses-sdk\b([^>]*)', manifest_text)
    sdk_text = uses.group(1) if uses else ''
    min_sdk = re.search(r'android:minSdkVersion=[\'"]([0-9]+)', sdk_text)
    target_sdk = re.search(r'android:targetSdkVersion=[\'"]([0-9]+)', sdk_text)
    min_sdk = int(min_sdk.group(1)) if min_sdk else 23
    target_sdk = int(target_sdk.group(1)) if target_sdk else 36
    compile_sdk = max(36, target_sdk)
    kotlin = any(p.suffix.lower() == '.kt' for p in sources)
    settings = "pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }\ndependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }\nrootProject.name = 'APKAutoGenerated'\ninclude ':app'\n"
    plugins = "plugins {\n    id 'com.android.application' version '8.13.2' apply false\n"
    if kotlin:
        plugins += "    id 'org.jetbrains.kotlin.android' version '2.2.20' apply false\n"
    plugins += '}\n'
    app_plugins = "    id 'com.android.application'\n" + ("    id 'org.jetbrains.kotlin.android'\n" if kotlin else '')
    app_build = "plugins {\n" + app_plugins + "}\nandroid {\n    namespace '" + package + "'\n    compileSdk " + str(compile_sdk) + "\n    defaultConfig {\n        applicationId '" + package + "'\n        minSdk " + str(min_sdk) + "\n        targetSdk " + str(target_sdk) + "\n        versionCode 1\n        versionName '1.0'\n    }\n}\ndependencies { implementation fileTree(dir: 'libs', include: ['*.jar']) }\n"
    (root / 'settings.gradle').write_text(settings, encoding='utf-8')
    (root / 'build.gradle').write_text(plugins, encoding='utf-8')
    (root / 'gradle.properties').write_text('org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\n', encoding='utf-8')
    (root / 'app' / 'build.gradle').write_text(app_build, encoding='utf-8')
    print(f'Created temporary Gradle configuration in {rel(root)} from existing Android source. It does not overwrite the repository on GitHub.')
    return True


def run(command, cwd, log):
    print('$ ' + ' '.join(map(str, command)) + f'  [{rel(cwd)}]')
    log.parent.mkdir(parents=True, exist_ok=True)
    with log.open('w', encoding='utf-8') as out:
        proc = subprocess.Popen(command, cwd=cwd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors='replace')
        for line in proc.stdout:
            print(line, end='')
            out.write(line)
        return proc.wait()


def report_detection(items):
    builds = gradle_roots(items)
    flutter, node = frameworks(items)
    sources = source_roots(items, builds)
    no_wrapper = [p for p in builds if not (p / 'gradlew').is_file()]
    if no_wrapper:
        version = gradle_version(no_wrapper[0], items)
    elif builds:
        version = 'wrapper'
    elif flutter or node:
        version = 'current'
    else:
        version = '8.13'
    outputs = {'gradle_version': version, 'has_flutter': str(bool(flutter)).lower(), 'has_node': str(bool(node)).lower(), 'has_gradle': str(bool(builds or sources)).lower()}
    if os.getenv('GITHUB_OUTPUT'):
        with open(os.environ['GITHUB_OUTPUT'], 'a', encoding='utf-8') as out:
            for key, value in outputs.items():
                out.write(f'{key}={value}\n')
    print('APKAuto project scan')
    for label, values in (('Gradle', builds), ('Flutter', flutter), ('Android source-only', sources)):
        print(f'{label} projects: {len(values)}')
        for value in values:
            suffix = f' (wrapper: {"yes" if (value / "gradlew").is_file() else "no"})' if label == 'Gradle' else ''
            print(f'  {rel(value)}{suffix}')
    print(f'JavaScript Android projects: {len(node)}')
    for value, kind in node:
        print(f'  {kind}: {rel(value)}')
    if not any((builds, flutter, node, sources)):
        print('No Android project structure found. The folder has no recognized build configuration, platform project, or AndroidManifest plus Java/Kotlin sources.')
        print('APKAuto will not invent app functionality or output a fake APK. Add the actual source/project files first.')
    print(f'Gradle version selected for projects without a Wrapper: {version}')


def build():
    items = list(files())
    builds = gradle_roots(items)
    flutter, node = frameworks(items)
    generated = []
    for root in source_roots(items, builds):
        if scaffold(root, items):
            generated.append(root)
    builds = list(dict.fromkeys(gradle_roots(list(files())) + generated))
    failures, artifact_roots = [], []
    for root in flutter:
        if not shutil.which('flutter'):
            failures.append(f'Flutter SDK not available: {rel(root)}')
            continue
        if not (root / 'android' / 'gradlew').exists():
            code = run(['flutter', 'create', '--platforms=android', '--project-name', re.sub(r'[^a-z0-9_]', '_', root.name.lower()), '.'], root, ROOT / 'apkauto-logs/flutter-create.log')
            if code:
                failures.append(f'Flutter Android project generation failed: {rel(root)}')
                continue
        code = run(['flutter', 'pub', 'get'], root, ROOT / 'apkauto-logs/flutter-dependencies.log')
        if code == 0:
            code = run(['flutter', 'build', 'apk', '--debug'], root, ROOT / 'apkauto-logs/flutter-build.log')
        if code:
            failures.append(f'Flutter build failed: {rel(root)}')
        else:
            artifact_roots.append(root)
    for root, kind in node:
        npm = shutil.which('npm')
        if not npm:
            failures.append(f'npm not available: {rel(root)} ({kind})')
            continue
        code = run([npm, 'ci'] if (root / 'package-lock.json').exists() else [npm, 'install'], root, ROOT / f'apkauto-logs/{kind}-install.log')
        android = root / ('platforms/android' if kind == 'cordova' else 'android')
        if code == 0 and kind == 'expo':
            code = run([npm, 'exec', '--', 'expo', 'prebuild', '--platform', 'android', '--non-interactive'], root, ROOT / 'apkauto-logs/expo-prebuild.log')
        elif code == 0 and kind == 'capacitor':
            if not android.exists():
                code = run([npm, 'exec', '--', 'cap', 'add', 'android'], root, ROOT / 'apkauto-logs/capacitor-add.log')
            if code == 0:
                code = run([npm, 'exec', '--', 'cap', 'sync', 'android'], root, ROOT / 'apkauto-logs/capacitor-sync.log')
        elif code == 0 and kind == 'cordova':
            if not android.exists():
                code = run([npm, 'exec', '--', 'cordova', 'platform', 'add', 'android'], root, ROOT / 'apkauto-logs/cordova-add.log')
            if code == 0:
                code = run([npm, 'exec', '--', 'cordova', 'build', 'android'], root, ROOT / 'apkauto-logs/cordova-build.log')
        if code:
            failures.append(f'{kind} Android preparation failed: {rel(root)}')
        elif android.exists():
            builds.append(android)
            artifact_roots.append(android)
    sdkmanager = shutil.which('sdkmanager')
    if sdkmanager:
        apis = {36}
        for root in builds:
            for path in list(root.rglob('*.gradle')) + list(root.rglob('*.gradle.kts')):
                for match in re.finditer(r'compileSdk(?:Version)?\s*(?:=|\()?\s*[\'"]?(\d+)', read(path)):
                    apis.add(int(match.group(1)))
        run([sdkmanager, '--install', *[f'platforms;android-{x}' for x in sorted(apis)], 'platform-tools', 'build-tools;36.0.0'], ROOT, ROOT / 'apkauto-logs/sdkmanager.log')
    task = os.getenv('APK_AUTO_TASK', 'assembleDebug')
    for index, root in enumerate(dict.fromkeys(builds), 1):
        wrapper = root / 'gradlew'
        if wrapper.is_file():
            wrapper.chmod(wrapper.stat().st_mode | 0o111)
            command = [str(wrapper), '--no-daemon', '--stacktrace', task]
        elif shutil.which('gradle'):
            command = ['gradle', '--no-daemon', '--stacktrace', task]
        else:
            failures.append(f'Neither Gradle Wrapper nor Gradle is available: {rel(root)}')
            continue
        code = run(command, root, ROOT / f'apkauto-logs/gradle-{index}.log')
        if code:
            retry = command[:-1] + ['--refresh-dependencies', '--no-build-cache', task]
            code = run(retry, root, ROOT / f'apkauto-logs/gradle-{index}-retry.log')
        if code:
            failures.append(f'Gradle build failed: {rel(root)} (exit {code})')
    output = ROOT / 'apkauto-artifacts'
    output.mkdir(exist_ok=True)
    count = 0
    search_roots = list(dict.fromkeys(builds + artifact_roots + flutter))
    for base in search_roots:
        for apk in base.rglob('*.apk'):
            if any(part in {'.git', '.gradle', 'node_modules'} for part in apk.parts) or 'outputs' not in apk.parts:
                continue
            target = output / f'{re.sub(r"[^A-Za-z0-9._-]+", "-", base.name or "project")}-{count + 1}-{apk.name}'
            shutil.copy2(apk, target)
            print(f'APK: {rel(target)}')
            count += 1
    if count == 0:
        failures.append('No APK was produced by the detected project(s).')
    (ROOT / 'apkauto-logs').mkdir(exist_ok=True)
    (ROOT / 'apkauto-logs/report.txt').write_text('\n'.join(failures) if failures else f'Success: {count} APK(s) produced.\n', encoding='utf-8')
    if failures:
        for failure in failures:
            print('ERROR: ' + failure)
        sys.exit(1)
    print(f'APKAuto build successful: {count} APK(s).')


if __name__ == '__main__':
    if len(sys.argv) != 2 or sys.argv[1] not in {'detect', 'build'}:
        sys.exit('Usage: apkauto-ci.py detect|build')
    items = list(files())
    if sys.argv[1] == 'detect':
        report_detection(items)
    else:
        build()
