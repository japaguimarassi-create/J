type Repair = { code: string; reason: string; kind: "python-colon" | "closing-delimiters" };
const pythonBlockStart = /^\s*(async\s+def|def|class|if|elif|else|for|while|try|except|finally|with|match|case)\b/;

function lineFromDiagnostic(diagnostic: string): number | null {
  const patterns = [/line\s+(\d+)/i, /:(\d+):\d+/];
  for (const pattern of patterns) {
    const match = diagnostic.match(pattern);
    if (match) return Number(match[1]);
  }
  return null;
}

function scanDelimiters(source: string) {
  const stack: string[] = [];
  const pairs: Record<string, string> = { ")": "(", "]": "[", "}": "{" };
  let quote = "";
  let escaped = false;
  let lineComment = false;
  let blockComment = false;

  for (let i = 0; i < source.length; i++) {
    const current = source[i];
    const next = source[i + 1];
    if (lineComment) {
      if (current === "\n") lineComment = false;
      continue;
    }
    if (blockComment) {
      if (current === "*" && next === "/") {
        blockComment = false;
        i++;
      }
      continue;
    }
    if (quote) {
      if (escaped) {
        escaped = false;
        continue;
      }
      if (current === "\\") {
        escaped = true;
        continue;
      }
      if (current === quote) quote = "";
      continue;
    }
    if (current === "/" && next === "/") {
      lineComment = true;
      i++;
      continue;
    }
    if (current === "/" && next === "*") {
      blockComment = true;
      i++;
      continue;
    }
    if (current === "#") {
      lineComment = true;
      continue;
    }
    if (current === "'" || current === '"' || current === "`") {
      quote = current;
      continue;
    }
    if (current === "(" || current === "[" || current === "{") {
      stack.push(current);
      continue;
    }
    if (current === ")" || current === "]" || current === "}") {
      if (stack.pop() !== pairs[current]) return { valid: false, stack: [] as string[], quote };
    }
  }
  return { valid: !quote && !blockComment, stack, quote };
}

export function proposeRepair(source: string, language: string, diagnostic: string): Repair | null {
  if (!diagnostic || /time limit|memory limit|segmentation fault|permission denied|module not found|no such file|network|out of memory/i.test(diagnostic)) return null;
  const languageName = language.toLowerCase();

  if (languageName.includes("python") && /expected ':'|invalid syntax/i.test(diagnostic)) {
    const lineNumber = lineFromDiagnostic(diagnostic);
    if (!lineNumber) return null;
    const lines = source.split("\n");
    const index = lineNumber - 1;
    const line = lines[index];
    if (line === undefined || !pythonBlockStart.test(line) || line.trimEnd().endsWith(":")) return null;
    lines[index] = line.replace(/\s+$/, "") + ":";
    return { code: lines.join("\n"), reason: "Dois-pontos ausente em uma declaração de bloco Python.", kind: "python-colon" };
  }

  const compilable = /c\+\+|c\s*\(|java|golang|go\s*\(/i.test(languageName);
  const eofError = /unexpected end|unexpected eof|end of input|reached end|expected ['"]?[})\]]|expected.*closing/i.test(diagnostic);
  if (!compilable || !eofError) return null;
  const scan = scanDelimiters(source);
  if (!scan.valid || scan.quote || scan.stack.length < 1 || scan.stack.length > 2) return null;
  const closers: Record<string, string> = { "(": ")", "[": "]", "{": "}" };
  const suffix = [...scan.stack].reverse().map((item) => closers[item]).join("");
  return { code: source + suffix, reason: "Delimitadores de fechamento ausentes no final do arquivo.", kind: "closing-delimiters" };
}

export function verifyRepair(source: string, candidate: Repair): boolean {
  if (candidate.code === source || candidate.code.length - source.length > 2) return false;

  if (candidate.kind === "closing-delimiters") {
    const suffix = candidate.code.slice(source.length);
    if (!/^[)\]}]{1,2}$/.test(suffix) || !candidate.code.startsWith(source)) return false;
    const scan = scanDelimiters(candidate.code);
    return scan.valid && scan.stack.length === 0 && !scan.quote;
  }

  if (candidate.kind === "python-colon") {
    const oldLines = source.split("\n");
    const newLines = candidate.code.split("\n");
    if (oldLines.length !== newLines.length) return false;
    let changed = 0;
    for (let i = 0; i < oldLines.length; i++) {
      if (oldLines[i] !== newLines[i]) {
        changed++;
        if (newLines[i] !== oldLines[i].replace(/\s+$/, "") + ":") return false;
        if (!pythonBlockStart.test(oldLines[i]) || oldLines[i].trimEnd().endsWith(":")) return false;
      }
    }
    return changed === 1;
  }
  return false;
}
