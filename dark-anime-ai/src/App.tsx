import { useMemo, useState } from "react";
import { Aperture, AudioLines, Clapperboard, ChevronDown, CircleHelp, Film, Gauge, Layers3, Mic2, Play, Plus, Settings2, Sparkles, Subtitles, WandSparkles, Download, Clock3, MonitorPlay, Check, AlertCircle } from "lucide-react";

type Format = "16:9" | "9:16" | "1:1";
type Scene = { title: string; detail: string; duration: string };

const examples = [
  "O verdadeiro potencial de Gohan do Futuro: por que ele poderia superar os androides?",
  "Os detalhes mais sombrios da história de Itachi que quase ninguém percebeu",
  "E se Gojo tivesse despertado uma expansão de domínio ainda mais poderosa?"
];

function buildOutline(prompt: string, minutes: number): Scene[] {
  const topic = prompt.trim().replace(/[?.!]+$/, "");
  const parts = [
    ["Abertura de impacto", "Comece com uma pergunta provocativa e uma imagem marcante"],
    ["Contexto", "Apresente o personagem, o arco e os acontecimentos essenciais"],
    ["Análise profunda", "Explore evidências, habilidades, decisões e consequências"],
    ["Ponto decisivo", "Construa o argumento central com ritmo crescente"],
    ["Conclusão", "Feche a análise e deixe uma pergunta para gerar discussão"]
  ];
  const total = Math.max(1, minutes);
  const weights = [0.08, 0.18, 0.34, 0.25, 0.15];
  return parts.map(([title, detail], i) => ({
    title,
    detail: i === 0 ? `${detail}. Tema: ${topic}.` : detail,
    duration: `${Math.max(1, Math.round(total * weights[i] * 10) / 10)} min`
  }));
}

export default function App() {
  const [prompt, setPrompt] = useState("");
  const [duration, setDuration] = useState("10");
  const [quality, setQuality] = useState("4K");
  const [style, setStyle] = useState("adaptive");
  const [format, setFormat] = useState<Format>("16:9");
  const [voice, setVoice] = useState("deep");
  const [music, setMusic] = useState(true);
  const [captions, setCaptions] = useState(true);
  const [project, setProject] = useState(false);
  const [tab, setTab] = useState("create");
  const scenes = useMemo(() => buildOutline(prompt, Number(duration) || 10), [prompt, duration]);
  const ready = prompt.trim().length >= 12;

  function createProject() {
    if (!ready) return;
    setProject(true);
    setTab("project");
  }

  return <main className="app-shell">
    <aside className="sidebar">
      <div className="brand"><div className="brand-mark"><Aperture size={22}/></div><div><strong>DARK<span>ANIME</span></strong><small>AI STUDIO</small></div></div>
      <div className="side-label">WORKSPACE</div>
      <button className={tab === "create" ? "nav-item active" : "nav-item"} onClick={() => setTab("create")}><WandSparkles size={17}/> Criar vídeo</button>
      <button className={tab === "project" ? "nav-item active" : "nav-item"} onClick={() => project && setTab("project")}><Film size={17}/> Projeto atual</button>
      <button className="nav-item" onClick={() => setTab("library")}><Layers3 size={17}/> Biblioteca</button>
      <div className="sidebar-bottom"><div className="engine-status"><span className="status-dot"/> <div><b>Estúdio preparado</b><small>Motor de renderização não conectado</small></div></div><div className="profile"><div className="avatar">DA</div><div><b>Meu estúdio</b><small>Plano local de criação</small></div><Settings2 size={17}/></div></div>
    </aside>

    <section className="main-area">
      <header className="topbar"><div className="breadcrumb">Workspace <span>/</span> <b>{tab === "project" ? "Projeto atual" : tab === "library" ? "Biblioteca" : "Novo vídeo"}</b></div><div className="top-actions"><span className="engine-pill"><span className="status-dot"/> Motor de vídeo: aguardando conexão</span><button className="icon-button" aria-label="Ajuda"><CircleHelp size={18}/></button></div></header>
      {tab === "create" && <div className="content">
        <div className="hero"><div className="eyebrow"><Sparkles size={14}/> CRIAÇÃO INTELIGENTE PARA ANIME</div><h1>Uma ideia.<br/><span>Um vídeo completo.</span></h1><p>Descreva o vídeo que você imagina. O estúdio organiza roteiro, cenas, narração e edição em um único fluxo.</p></div>
        <div className="workspace-grid">
          <section className="panel prompt-panel">
            <div className="panel-heading"><div><span className="step">01</span><div><h2>Descreva seu vídeo</h2><p>Quanto mais contexto, melhor será o planejamento.</p></div></div><span className="required">PROMPT</span></div>
            <textarea value={prompt} onChange={e => setPrompt(e.target.value)} placeholder="Ex.: Crie um vídeo dark de 10 minutos analisando o verdadeiro potencial de Gohan do Futuro, comparando suas habilidades com os androides..." maxLength={3000}/>
            <div className="prompt-footer"><span>{prompt.length}/3000 caracteres</span><button className="text-button" onClick={() => setPrompt(examples[Math.floor(Math.random()*examples.length)])}><Sparkles size={14}/> Usar exemplo</button></div>
            <div className="divider"/>
            <div className="panel-heading compact"><div><span className="step">02</span><div><h2>Configuração do vídeo</h2><p>Os padrões podem ser alterados em cada projeto.</p></div></div></div>
            <div className="fields-grid">
              <label>Duração<select value={duration} onChange={e => setDuration(e.target.value)}><option value="1">1 minuto</option><option value="3">3 minutos</option><option value="5">5 minutos</option><option value="10">10 minutos</option><option value="15">15 minutos</option><option value="20">20 minutos</option><option value="30">30 minutos</option></select></label>
              <label>Resolução<select value={quality} onChange={e => setQuality(e.target.value)}><option>720p</option><option>1080p</option><option>4K</option></select></label>
              <label>Estilo visual<select value={style} onChange={e => setStyle(e.target.value)}><option value="adaptive">Adaptativo — IA escolhe</option><option value="cinematic">Dark cinematográfico</option><option value="manga">Mangá animado</option><option value="anime">Anime dinâmico</option></select></label>
              <label>Formato<select value={format} onChange={e => setFormat(e.target.value as Format)}><option>16:9</option><option>9:16</option><option>1:1</option></select></label>
            </div>
            <div className="divider"/>
            <div className="panel-heading compact"><div><span className="step">03</span><div><h2>Áudio e acabamento</h2><p>Defina a identidade sonora do vídeo.</p></div></div></div>
            <div className="fields-grid">
              <label>Voz da narração<select value={voice} onChange={e => setVoice(e.target.value)}><option value="deep">Masculina — grave e documental</option><option value="neutral">Masculina — neutra</option><option value="female">Feminina — dramática</option><option value="none">Sem narração</option></select></label>
              <div className="toggle-stack"><label className="toggle-row"><span><AudioLines size={16}/> Música e efeitos</span><input type="checkbox" checked={music} onChange={e => setMusic(e.target.checked)}/></label><label className="toggle-row"><span><Subtitles size={16}/> Legendas sincronizadas</span><input type="checkbox" checked={captions} onChange={e => setCaptions(e.target.checked)}/></label></div>
            </div>
            <button className="create-button" disabled={!ready} onClick={createProject}><WandSparkles size={18}/> Criar planejamento do vídeo <span>→</span></button>
            <div className="fine-print"><AlertCircle size={13}/> Nesta versão, o estúdio cria o planejamento. A geração e exportação do MP4 dependem da conexão dos motores externos.</div>
          </section>
          <aside className="right-column">
            <div className="preview-card"><div className="preview-top"><span>VISUAL DO PROJETO</span><span className="live-dot">● ADAPTIVE</span></div><div className="preview-art"><div className="orb orb-one"/><div className="orb orb-two"/><div className="preview-lines"/><div className="preview-center"><Aperture size={42}/><b>DARK<br/>ANIME</b><small>STORY ENGINE</small></div><div className="preview-bottom"><span>ANIME • CINEMATIC • DARK</span><span>4K READY</span></div></div><div className="preview-meta"><div><small>DURAÇÃO</small><b>{duration} MIN</b></div><div><small>RESOLUÇÃO</small><b>{quality}</b></div><div><small>FORMATO</small><b>{format}</b></div></div></div>
            <div className="pipeline-card"><div className="pipeline-title"><h3>Fluxo de produção</h3><span>05 ETAPAS</span></div>{[{icon:Sparkles,name:"Roteiro inteligente",desc:"Estrutura e narrativa"},{icon:Film,name:"Direção de cenas",desc:"Sequência visual"},{icon:Mic2,name:"Narração",desc:"Voz e interpretação"},{icon:AudioLines,name:"Edição e áudio",desc:"Ritmo e sincronização"},{icon:Download,name:"Renderização",desc:"Exportação MP4"}].map((item,i)=><div className="pipeline-row" key={item.name}><div className="pipeline-icon"><item.icon size={16}/></div><div><b>{item.name}</b><small>{item.desc}</small></div><span className="pending">PENDENTE</span></div>)}</div>
            <div className="tip-card"><Gauge size={18}/><div><b>Qualidade com consistência</b><p>O modo adaptativo escolhe a linguagem visual conforme o anime, o tema e o tom do roteiro.</p></div></div>
          </aside>
        </div>
      </div>}
      {tab === "project" && <div className="content"><div className="page-title"><div className="eyebrow"><Clapperboard size={14}/> PROJETO</div><h1>Plano de produção</h1><p>Estrutura inicial criada a partir do seu prompt.</p></div>{project ? <><div className="project-summary panel"><div><small>TEMA DO VÍDEO</small><h2>{prompt}</h2></div><div className="summary-chips"><span>{duration} min</span><span>{quality}</span><span>{format}</span><span>{style === "adaptive" ? "Adaptativo" : style}</span></div></div><div className="panel scenes-panel"><div className="panel-heading"><div><span className="step">✓</span><div><h2>Estrutura narrativa</h2><p>Divisão preliminar para orientar o roteiro e a montagem.</p></div></div></div>{scenes.map((scene,i)=><div className="scene-row" key={scene.title}><div className="scene-number">{String(i+1).padStart(2,"0")}</div><div className="scene-info"><b>{scene.title}</b><p>{scene.detail}</p></div><span className="scene-time"><Clock3 size={13}/>{scene.duration}</span></div>)}</div><div className="notice"><AlertCircle size={18}/><div><b>Próxima integração necessária</b><p>O planejamento está pronto. Para gerar o vídeo real, é necessário conectar um provedor de geração visual, um serviço de voz e o renderizador FFmpeg no backend. Nenhum MP4 foi renderizado nesta etapa.</p></div></div><button className="secondary-button" onClick={() => setTab("create")}>← Voltar e editar</button></> : <div className="empty-state"><Film size={32}/><h2>Nenhum projeto criado</h2><p>Volte ao criador e envie um prompt para montar o primeiro planejamento.</p><button className="create-button" onClick={() => setTab("create")}>Criar projeto</button></div>}</div>}
      {tab === "library" && <div className="content"><div className="page-title"><div className="eyebrow"><Layers3 size={14}/> BIBLIOTECA</div><h1>Seus projetos</h1><p>Os projetos criados nesta sessão aparecem aqui futuramente.</p></div><div className="empty-state"><Layers3 size={32}/><h2>Biblioteca inicializada</h2><p>O armazenamento persistente e o histórico de gerações ainda precisam ser conectados.</p><button className="secondary-button" onClick={() => setTab("create")}>Começar um vídeo</button></div></div>}
    </section>
  </main>;
}