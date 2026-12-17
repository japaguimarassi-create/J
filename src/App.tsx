import { useEffect, useState } from "react";
import { getConnectomeGraph, getHealth, planGame, sendChat } from "./lib/api";
import type { NeuralGraph as NeuralGraphData } from "./components/NeuralScene";
import NeuralScene from "./components/NeuralScene";
import { languageTargets } from "./lib/languages";

type View = "chat" | "games" | "training" | "brain";
type Message = { id: number; role: "user" | "assistant"; text: string };

const navItems: { id: View; label: string; glyph: string }[] = [
  { id: "chat", label: "Conversa", glyph: "✳" },
  { id: "games", label: "Jogar", glyph: "⌁" },
  { id: "training", label: "Treinamento", glyph: "◌" },
  { id: "brain", label: "Rede neural", glyph: "⌘" }
];

function App() {
  const [view, setView] = useState<View>("chat");
  const [draft, setDraft] = useState("");
  const [messages, setMessages] = useState<Message[]>([]);
  const [busy, setBusy] = useState(false);
  const [apiOnline, setApiOnline] = useState(false);
  const [neuralGraph, setNeuralGraph] = useState<NeuralGraphData | null>(null);
  const [connectomeMessage, setConnectomeMessage] = useState("Verificando dados anatômicos...");

  useEffect(() => {
    let active = true;
    getHealth().then(() => { if (active) setApiOnline(true); }).catch(() => { if (active) setApiOnline(false); });
    getConnectomeGraph().then((result) => {
      if (!active) return;
      setNeuralGraph(result.graph);
      setConnectomeMessage(result.message);
    });
    return () => { active = false; };
  }, []);

  async function submit(value = draft) {
    const message = value.trim();
    if (!message || busy) return;
    setMessages((current) => [...current, { id: Date.now(), role: "user", text: message }]);
    setDraft("");
    setBusy(true);
    const gameRequest = view === "games" || /\b(jogue|jogar|play|game)\b/i.test(message);
    const reply = gameRequest ? await planGame(message) : await sendChat(message);
    setMessages((current) => [...current, { id: Date.now() + 1, role: "assistant", text: reply.message }]);
    setBusy(false);
  }

  const heading = {
    chat: ["Converse sem limites de formato.", "Uma interface para raciocínio, criação, código e ferramentas."],
    games: ["Entre no jogo. Com permissão.", "Descreva o jogo. A Flyer prepara um plano e solicita as permissões necessárias."],
    training: ["Cada etapa precisa provar seu resultado.", "Morse → binário → 55+ idiomas → aprendizado por reforço."],
    brain: ["Uma arquitetura neural observável.", "Explore o grafo 3D quando os dados reais estiverem conectados."]
  }[view];

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand-lockup">
          <div className="brand-mark"><span>F</span><i /></div>
          <div><strong>flyer<span>.</span></strong><small>INTELLIGENCE SYSTEM</small></div>
        </div>
        <div className="workspace-label">WORKSPACE <span>01</span></div>
        <nav className="nav-list" aria-label="Navegação principal">
          {navItems.map((item) => (
            <button key={item.id} className={view === item.id ? "nav-item active" : "nav-item"} onClick={() => setView(item.id)}>
              <span className="nav-glyph">{item.glyph}</span>{item.label}
              {item.id === "games" && <span className="nav-tag">BETA</span>}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="mini-brain"><div className="mini-brain-core" /><span /><i /><b /></div>
          <div><strong>Flyer Core</strong><small>Estrutura inicial</small></div><span className="status-dot" />
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumb"><span>FLYER AI</span><b>/</b><strong>{navItems.find((item) => item.id === view)?.label.toUpperCase()}</strong></div>
          <div className="topbar-right"><div className="build-label"><span className="pulse-dot" /> BUILD 0.1 / FOUNDATION</div><button className="avatar-button" aria-label="Perfil">J</button></div>
        </header>

        <section className="content-area">
          <div className="page-heading">
            <div className="eyebrow"><span className="eyebrow-line" /> INDEPENDENT COGNITIVE PROJECT</div>
            <h1>{heading[0]}</h1><p>{heading[1]}</p>
          </div>

          {view === "chat" && (
            <div className="chat-layout">
              <section className="chat-stage">
                {messages.length === 0 ? (
                  <div className="empty-stage">
                    <div className="orb-wrap"><div className="orb-ring ring-one" /><div className="orb-ring ring-two" /><div className="orb"><div className="orb-inner">F</div></div><span className="orb-spark spark-a" /><span className="orb-spark spark-b" /><span className="orb-spark spark-c" /></div>
                    <div className="stage-caption"><span className="status-dot" /> CORE INITIALIZING <i>·</i> MODEL NOT TRAINED</div>
                    <h2>O próximo passo começa<br /><em>com uma ideia.</em></h2>
                    <p>Converse, desenvolva um projeto ou peça para preparar uma sessão de jogo.</p>
                    <div className="prompt-grid">
                      <button onClick={() => void submit("Crie um plano para desenvolver um aplicativo Android.")}><span>↗</span><b>Construir</b><small>Planejar um projeto</small></button>
                      <button onClick={() => { setView("games"); setDraft("Quero que você jogue xadrez"); }}><span>⌁</span><b>Jogar</b><small>Preparar uma partida</small></button>
                      <button onClick={() => void submit("Explique como projetar uma rede neural modular.")}><span>⌘</span><b>Raciocinar</b><small>Explorar uma ideia</small></button>
                    </div>
                  </div>
                ) : (
                  <div className="message-list">
                    {messages.map((message) => (
                      <article className={"message " + message.role} key={message.id}>
                        <div className="message-avatar">{message.role === "user" ? "J" : "F"}</div>
                        <div className="message-body"><span>{message.role === "user" ? "VOCÊ" : "FLYER SYSTEM"}</span><p>{message.text}</p></div>
                      </article>
                    ))}
                    {busy && <div className="thinking-line"><span /><span /><span /> Preparando resposta...</div>}
                  </div>
                )}
                <form className="composer" onSubmit={(event) => { event.preventDefault(); void submit(); }}>
                  <textarea value={draft} onChange={(event) => setDraft(event.target.value)} onKeyDown={(event) => { if (event.key === "Enter" && !event.shiftKey) { event.preventDefault(); void submit(); } }} placeholder="Escreva uma ideia, tarefa ou jogo..." rows={1} />
                  <div className="composer-footer"><span><i /> {apiOnline ? "SERVIDOR CONECTADO" : "MODO DE CONSTRUÇÃO"}</span><button type="submit" disabled={!draft.trim() || busy}>{busy ? "…" : "Enviar"} <b>↗</b></button></div>
                </form>
              </section>
              <aside className="right-rail">
                <div className="rail-card">
                  <div className="card-kicker">SYSTEM STATUS <span>01</span></div>
                  <div className="system-status"><span className="status-dot" /><div><b>Foundation online</b><small>Interface e API scaffold</small></div></div>
                  <div className="system-status pending"><span className="status-ring" /><div><b>Neural weights</b><small>Aguardando treinamento</small></div></div>
                  <div className="system-status pending"><span className="status-ring" /><div><b>Morse-256 teacher</b><small>Integração bloqueada até validação</small></div></div>
                </div>
                <div className="rail-card language-card">
                  <div className="card-kicker">LANGUAGE TARGET <span>02</span></div>
                  <div className="language-number">{languageTargets.length}<small> / 55 MIN.</small></div>
                  <div className="progress-track"><span style={{ width: "0%" }} /></div>
                  <p>{languageTargets.length} idiomas mapeados como alvo de treinamento. Nenhum idioma está validado ainda.</p>
                </div>
                <div className="rail-note"><span>✳</span><p>Uma base independente. A Morse-256 será professora somente após concluir e passar pela validação.</p></div>
              </aside>
            </div>
          )}

          {view === "games" && (
            <div className="feature-grid">
              <div className="feature-main">
                <div className="feature-icon">⌁</div><div className="card-kicker">REAL-TIME GAME AGENT</div>
                <h2>De qualquer gênero<br /><em>a uma estratégia.</em></h2>
                <p>O objetivo é interpretar a tela, entender regras e estado da partida, planejar decisões e agir por integrações autorizadas.</p>
                <div className="game-examples"><span>XADREZ</span><span>DAMAS</span><span>2D</span><span>3D</span><span>CONTRA BOTS</span></div>
                <button className="primary-action" onClick={() => { setDraft("Quero que você jogue xadrez"); setView("chat"); }}>Preparar uma partida <b>↗</b></button>
              </div>
              <div className="feature-side">
                <div className="card-kicker">EXECUTION PIPELINE</div>
                {["Identificar jogo e plataforma", "Pesquisar o título no ambiente indicado", "Analisar regras, tela e estado", "Solicitar permissão para controlar", "Agir e adaptar a estratégia"].map((step, index) => <div className="pipeline-step" key={step}><span>0{index + 1}</span><p>{step}</p></div>)}
                <div className="permission-note">Nenhuma ação externa é executada nesta versão inicial.</div>
              </div>
            </div>
          )}

          {view === "training" && (
            <div className="training-board">
              {[
                ["01", "Morse", "Destilação da professora Morse-256", "AGUARDANDO VALIDAÇÃO"],
                ["02", "Binário", "Aprendizado de representação binária", "BLOQUEADO"],
                ["03", "55+ idiomas", "Treino linguístico multilíngue", "BLOQUEADO"],
                ["04", "Reforço", "Ambientes de jogos e avaliação", "BLOQUEADO"]
              ].map((stage) => <div className="training-row" key={stage[0]}><span>{stage[0]}</span><div><h3>{stage[1]}</h3><p>{stage[2]}</p></div><small>{stage[3]}</small></div>)}
              <div className="training-footnote">A previsão de término da Morse-256 é por volta de 21:35. A Flyer-AI não importa pesos antes de receber o artefato e o relatório de avaliação aprovados.</div>
            </div>
          )}

          {view === "brain" && (
            <div className="brain-board">
              <div className="brain-visual"><NeuralScene graph={neuralGraph} /></div>
              <div className="brain-copy"><div className="card-kicker">NEURAL ARCHITECTURE</div><h2>Biologia como referência.<br /><em>Aprendizado como evolução.</em></h2><p>O grafo 3D renderiza a estrutura anatômica quando os arquivos normalizados são conectados. A atividade neural dinâmica só será exibida quando houver dados de simulação ou inferência.</p><div className="connectome-status">{connectomeMessage}</div><div className="brain-metrics"><div><b>{(neuralGraph?.nodes.length ?? 0).toLocaleString("pt-BR")}</b><span>NEURÔNIOS EXIBIDOS</span></div><div><b>{(neuralGraph?.edges.length ?? 0).toLocaleString("pt-BR")}</b><span>SINAPSES EXIBIDAS</span></div><div><b>{neuralGraph ? "ESTRUTURAL" : "—"}</b><span>ATIVIDADE REAL</span></div></div></div>
            </div>
          )}
        </section>
        <footer className="app-footer"><span>FLYER AI © 2026</span><span>INDEPENDENT BUILD <i>•</i> PERMISSION-FIRST</span></footer>
      </main>
    </div>
  );
}

export default App;
