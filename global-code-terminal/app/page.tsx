"use client";

import { ChangeEvent, KeyboardEvent, useEffect, useMemo, useRef, useState } from "react";
import { proposeRepair, verifyRepair } from "@/lib/repair";

type Language = { id: number; name: string; version: string; aliases: string[] };
type Result = {
  stdout: string; stderr: string; compileOutput: string; message: string;
  status: { id: number; description: string }; time: string | null; memory: number | null;
};
type Activity = { label: string; detail: string; state: "done" | "active" | "failed" };

const extensionHints: Record<string, string[]> = {
  py:["python"],pyw:["python"],js:["javascript","node"],mjs:["javascript"],cjs:["javascript"],
  ts:["typescript"],tsx:["typescript"],jsx:["javascript"],c:["c (gcc)","c"],h:["c (gcc)"],
  cpp:["c++","cpp"],cc:["c++"],cxx:["c++"],java:["java"],kt:["kotlin"],rs:["rust"],
  go:["go"],rb:["ruby"],php:["php"],cs:["c#"],swift:["swift"],dart:["dart"],lua:["lua"],
  pl:["perl"],r:["r"],sh:["bash"],bash:["bash"],sql:["sql"],hs:["haskell"],ex:["elixir"],
  erl:["erlang"],scala:["scala"],fs:["f#"],clj:["clojure"],jl:["julia"],m:["objective-c"],
  mm:["objective-c"],pas:["pascal"],lisp:["common lisp"],scm:["scheme"],asm:["assembly"],
  cob:["cobol"],d:["d"]
};

function formatResult(result: Result | null) {
  if (!result) return "Aguardando execução...";
  const blocks = [
    result.stdout || "",
    result.compileOutput ? "[COMPILAÇÃO]\n" + result.compileOutput : "",
    result.stderr ? "[STDERR]\n" + result.stderr : "",
    result.message ? "[MENSAGEM]\n" + result.message : ""
  ].filter(Boolean);
  return blocks.join("\n\n") || (result.status?.description || "Processo finalizado sem saída.");
}
function isSuccess(result: Result) { return result.status?.id === 3; }
function getDiagnostic(result: Result) {
  return [result.compileOutput,result.stderr,result.message].filter(Boolean).join("\n");
}

export default function Home() {
  const [languages,setLanguages] = useState<Language[]>([]);
  const [selectedId,setSelectedId] = useState<number | null>(null);
  const [languageSearch,setLanguageSearch] = useState("");
  const [code,setCode] = useState('print("Hello, world!")');
  const [stdin,setStdin] = useState("");
  const [filename,setFilename] = useState("main.py");
  const [autoRepair,setAutoRepair] = useState(true);
  const [loading,setLoading] = useState(false);
  const [engineReady,setEngineReady] = useState(false);
  const [stage,setStage] = useState("INATIVO");
  const [result,setResult] = useState<Result | null>(null);
  const [activities,setActivities] = useState<Activity[]>([]);
  const [notice,setNotice] = useState("");
  const [fixState,setFixState] = useState("");
  const [uploadedName,setUploadedName] = useState("");
  const fileRef = useRef<HTMLInputElement>(null);
  const editorRef = useRef<HTMLTextAreaElement>(null);

  useEffect(() => {
    let active = true;
    fetch("/api/languages")
      .then(async (response) => {
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || "Falha no catálogo.");
        if (!active) return;
        const items: Language[] = data.languages || [];
        setLanguages(items);
        setEngineReady(items.length > 0);
        const preferred = items.find((item) => item.name.toLowerCase().includes("python"));
        if (preferred) setSelectedId(preferred.id);
      })
      .catch((error) => {
        if (!active) return;
        setNotice(error.message || "Executor indisponível.");
        setEngineReady(false);
      });
    return () => { active = false; };
  }, []);

  const selectedLanguage = languages.find((item) => item.id === selectedId) || null;
  const visibleLanguages = useMemo(() => {
    const query = languageSearch.trim().toLowerCase();
    if (!query) return languages;
    return languages.filter((item) => (item.name + " " + item.version + " " + item.aliases.join(" ")).toLowerCase().includes(query));
  }, [languages,languageSearch]);

  async function executeOnce(source: string): Promise<Result> {
    setStage("ENVIANDO");
    const response = await fetch("/api/run", {
      method:"POST",
      headers:{"Content-Type":"application/json"},
      body:JSON.stringify({code:source,stdin,languageId:selectedId})
    });
    const payload = await response.json();
    if (!response.ok || !payload.token) throw new Error(payload.error || "Não foi possível iniciar a execução.");
    setStage("EXECUTANDO");
    const started = Date.now();
    while (Date.now() - started < 30000) {
      await new Promise((resolve) => setTimeout(resolve,650));
      const poll = await fetch("/api/result/" + encodeURIComponent(payload.token),{cache:"no-store"});
      const data = await poll.json();
      if (!poll.ok) throw new Error(data.error || "Falha ao consultar a execução.");
      if (data.status && data.status.id > 2) return data as Result;
    }
    throw new Error("Tempo de resposta excedido. A execução pode continuar na fila do serviço.");
  }

  async function run() {
    if (loading) return;
    if (!code.trim()) { setNotice("Insira o código ou envie um arquivo."); return; }
    if (!selectedId) { setNotice("Selecione uma linguagem."); return; }
    setLoading(true);
    setNotice("");
    setResult(null);
    setFixState("");
    setActivities([{label:"Recebido",detail:"Entrada validada na interface.",state:"done"}]);
    const originalCode = code;

    try {
      const first = await executeOnce(originalCode);
      setActivities((current) => [...current,{label:"Execução inicial",detail:first.status.description,state:isSuccess(first) ? "done" : "failed"}]);
      if (isSuccess(first)) {
        setResult(first);
        setStage("CONCLUÍDO");
        return;
      }

      const diagnostic = getDiagnostic(first);
      const repair = autoRepair && (first.status.id === 6 || /SyntaxError|IndentationError/.test(diagnostic))
        ? proposeRepair(originalCode,selectedLanguage?.name || "",diagnostic)
        : null;

      if (!repair) {
        setResult(first);
        setStage("ERRO");
        setFixState(autoRepair ? "Nenhuma correção segura foi identificada. O código original foi preservado." : "Autocorreção desativada.");
        return;
      }

      setStage("VERIFICAÇÃO 1/2");
      setActivities((current) => [...current,{label:"Verificação 1/2",detail:"Candidato limitado a uma alteração sintática pequena.",state:"active"}]);
      const factorOne = repair.code !== originalCode &&
        repair.code.startsWith(originalCode.slice(0,Math.min(originalCode.length,repair.code.length))) &&
        repair.code.length - originalCode.length <= 2;
      if (!factorOne) {
        setResult(first);
        setStage("REPARO BLOQUEADO");
        setFixState("Verificação 1/2 reprovada: a alteração ultrapassaria o limite permitido.");
        return;
      }

      setStage("VERIFICAÇÃO 2/2");
      const factorTwo = verifyRepair(originalCode,repair);
      if (!factorTwo) {
        setResult(first);
        setStage("REPARO BLOQUEADO");
        setFixState("Verificação 2/2 reprovada: a estrutura da alteração não passou na checagem independente.");
        return;
      }

      setActivities((current) => current.map((item) =>
        item.label === "Verificação 1/2"
          ? {...item,state:"done",detail:"Primeiro filtro aprovado."}
          : item
      ));
      setActivities((current) => [...current,{label:"Verificação 2/2",detail:repair.reason + " Estrutura aprovada.",state:"done"}]);

      const second = await executeOnce(repair.code);
      if (isSuccess(second)) {
        setCode(repair.code);
        setResult(second);
        setFixState("Correção aplicada e confirmada por uma nova execução. Uma única tentativa de reparo foi permitida.");
        setActivities((current) => [...current,{label:"Reexecução",detail:"Sucesso após a correção.",state:"done"}]);
        setStage("CORRIGIDO");
      } else {
        setCode(originalCode);
        setResult(first);
        setFixState("A reexecução falhou. Alteração descartada; seu código original foi restaurado. Nenhuma segunda correção será tentada.");
        setActivities((current) => [...current,{label:"Reexecução",detail:"Falhou; correção revertida.",state:"failed"}]);
        setStage("REVERTIDO");
      }
    } catch (error: any) {
      setStage("FALHA");
      setNotice(error?.message || "Erro inesperado no executor.");
      setActivities((current) => [...current,{label:"Execução",detail:error?.message || "Falha inesperada.",state:"failed"}]);
    } finally {
      setLoading(false);
    }
  }

  async function loadFile(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!file) return;
    if (file.size > 60000) {
      setNotice("O arquivo ultrapassa o limite de 60 KB.");
      event.target.value = "";
      return;
    }
    try {
      const content = await file.text();
      setCode(content);
      setFilename(file.name);
      setUploadedName(file.name);
      setNotice("");
      const extension = file.name.split(".").pop()?.toLowerCase() || "";
      const hints = extensionHints[extension] || [];
      const match = languages.find((item) => hints.some((hint) =>
        (item.name + " " + item.aliases.join(" ")).toLowerCase().includes(hint)
      ));
      if (match) setSelectedId(match.id);
    } catch {
      setNotice("Não foi possível ler este arquivo como texto.");
    }
    event.target.value = "";
  }

  function handleEditorKey(event: KeyboardEvent<HTMLTextAreaElement>) {
    if (event.key === "Tab") {
      event.preventDefault();
      const target = event.currentTarget;
      const start = target.selectionStart;
      const end = target.selectionEnd;
      setCode(code.slice(0,start) + "  " + code.slice(end));
      requestAnimationFrame(() => { target.selectionStart = target.selectionEnd = start + 2; });
    }
    if ((event.ctrlKey || event.metaKey) && event.key === "Enter") {
      event.preventDefault();
      void run();
    }
  }

  const lineCount = Math.max(1,code.split("\n").length);
  const success = result ? isSuccess(result) : false;

  return (
    <main className="shell">
      <header className="topbar">
        <div className="brand">
          <div className="brand-mark"><span>GE</span></div>
          <div>
            <div className="brand-name">GLOBAL<span>_EXECUTOR</span></div>
            <div className="brand-sub">ONE INPUT. ONE RUN. NO NOISE.</div>
          </div>
        </div>
        <div className="engine-state">
          <span className={"pulse " + (engineReady ? "online" : "offline")}></span>
          <span>{engineReady ? "ENGINE ONLINE" : "CONNECTING ENGINE"}</span>
        </div>
      </header>

      <section className="workspace">
        <div className="section-heading">
          <div>
            <div className="eyebrow">EXECUTION CORE / 01</div>
            <h1>Terminal global</h1>
            <p>Envie código. Execute. Corrija somente quando a alteração for comprovadamente segura.</p>
          </div>
          <div className="mode-chip"><span></span> SANDBOXED RUN</div>
        </div>

        <section className="panel input-panel">
          <div className="panel-head">
            <div className="panel-title"><span className="square-icon">{"{ }"}</span> ENTRADA DE CÓDIGO</div>
            <div className="panel-tools">
              <span className="file-label">{uploadedName || filename}</span>
              <button className="tool-button" onClick={() => fileRef.current?.click()} type="button">＋ ARQUIVO</button>
              <input ref={fileRef} className="hidden-input" type="file" onChange={loadFile} />
            </div>
          </div>
          <div className="editor-window">
            <div className="editor-gutter" aria-hidden="true">
              {Array.from({length:lineCount},(_,index) => <span key={index}>{index + 1}</span>)}
            </div>
            <textarea
              ref={editorRef}
              className="code-editor"
              spellCheck={false}
              autoCapitalize="off"
              autoCorrect="off"
              autoComplete="off"
              value={code}
              onChange={(event) => setCode(event.target.value)}
              onKeyDown={handleEditorKey}
              aria-label="Código para execução"
              placeholder="Digite ou cole seu código aqui..."
            />
          </div>
          <div className="editor-foot">
            <span>{code.length.toLocaleString("pt-BR")} CHARS</span>
            <span>{lineCount} LINHAS</span>
            <span>CTRL + ENTER PARA EXECUTAR</span>
          </div>
        </section>

        <section className="controls-grid">
          <div className="panel control-panel">
            <label className="control-label" htmlFor="language-search">LINGUAGEM / RUNTIME</label>
            <input id="language-search" className="language-search" value={languageSearch} onChange={(event) => setLanguageSearch(event.target.value)} placeholder="Buscar linguagem..." />
            <select className="language-select" value={selectedId ?? ""} onChange={(event) => setSelectedId(Number(event.target.value))} aria-label="Selecionar linguagem">
              <option value="" disabled>Selecione uma linguagem</option>
              {visibleLanguages.map((item) => <option value={item.id} key={item.id}>{item.name}{item.version ? " · " + item.version : ""}</option>)}
            </select>
          </div>
          <div className="panel control-panel stdin-panel">
            <label className="control-label" htmlFor="stdin-input">STDIN / ENTRADA PADRÃO</label>
            <textarea id="stdin-input" className="stdin-input" value={stdin} onChange={(event) => setStdin(event.target.value)} placeholder="Opcional: dados enviados para o programa..." spellCheck={false} />
          </div>
        </section>

        <section className="action-row">
          <label className="repair-toggle">
            <input type="checkbox" checked={autoRepair} onChange={(event) => setAutoRepair(event.target.checked)} />
            <span className="toggle-ui"></span>
            <span>AUTOCORREÇÃO SEGURA</span>
          </label>
          <div className="repair-limit">2 FATORES · 1 REPARO · 1 REEXECUÇÃO</div>
          <button className="run-button" onClick={run} disabled={loading || !engineReady}>
            <span className="run-symbol">{loading ? "···" : "▶"}</span>
            {loading ? "EXECUTANDO" : "EXECUTAR"}
          </button>
        </section>

        {notice ? <div className="notice"><span>!</span>{notice}</div> : null}

        <section className="panel output-panel">
          <div className="panel-head output-head">
            <div className="panel-title"><span className="terminal-icon">›_</span> SAÍDA DO TERMINAL</div>
            <div className={"status-pill " + (success ? "status-success" : result ? "status-error" : loading ? "status-running" : "")}>
              <span></span>{stage}
            </div>
          </div>
          <div className="terminal-output">
            <div className="terminal-prompt"><span>executor</span> <b>~</b> $ resultado --latest</div>
            <pre>{result ? formatResult(result) : "A saída do programa aparecerá aqui."}</pre>
          </div>
          {result ? (
            <div className="metrics-row">
              <div><span>TEMPO</span><strong>{result.time ? result.time + " s" : "—"}</strong></div>
              <div><span>MEMÓRIA</span><strong>{result.memory ? result.memory.toLocaleString("pt-BR") + " KB" : "—"}</strong></div>
              <div><span>STATUS</span><strong>{result.status.description}</strong></div>
            </div>
          ) : null}
          {fixState ? <div className={"fix-note " + (success ? "fix-ok" : "fix-warn")}>{fixState}</div> : null}
        </section>

        {activities.length > 0 ? (
          <section className="activity-panel">
            <div className="activity-title">EXECUTION TRACE</div>
            <div className="activity-list">
              {activities.map((item,index) => (
                <div className="activity-item" key={item.label + index}>
                  <span className={"activity-dot " + item.state}></span>
                  <div><strong>{item.label}</strong><small>{item.detail}</small></div>
                </div>
              ))}
            </div>
          </section>
        ) : null}
      </section>

      <footer className="footer">
        <span>GLOBAL_EXECUTOR <b>v1.0</b></span>
        <span>EXECUÇÃO ISOLADA · SAÍDA TEMPORÁRIA · SEM IA OBRIGATÓRIA</span>
      </footer>
    </main>
  );
}
