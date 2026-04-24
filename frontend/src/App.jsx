import { useState } from "react";
import "./App.css";

export default function App() {
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [data, setData] = useState(null);
  const [processedImage, setProcessedImage] = useState(null);
  const [processedLabel, setProcessedLabel] = useState("");
  const [loadingData, setLoadingData] = useState(false);
  const [loadingFace, setLoadingFace] = useState(false);
  const [loadingBlur, setLoadingBlur] = useState(false);
  const [erro, setErro] = useState(null);

  function handleLimpar() {
    setFile(null);
    setPreview(null);
    setData(null);
    setProcessedImage(null);
    setProcessedLabel("");
    setErro(null);
  }

  function handleFileChange(e) {
    const selected = e.target.files[0];

    if (!selected) return;

    setErro(null);

    const tiposPermitidos = ["image/jpeg", "image/png", "image/webp"];
    if (!tiposPermitidos.includes(selected.type)) {
      setErro("Formato não suportado. Envie uma imagem JPG, PNG ou WEBP.");
      return;
    }

    const tamanhoMaximo = 10 * 1024 * 1024;
    if (selected.size > tamanhoMaximo) {
      setErro("A imagem é muito grande. O limite é 10MB.");
      return;
    }

    setFile(selected);
    setPreview(URL.createObjectURL(selected));
    setData(null);
    setProcessedImage(null);
    setProcessedLabel("");
  }

  async function handleUpload() {
    if (!file) return;

    setLoadingData(true);
    setData(null);
    setProcessedImage(null);
    setProcessedLabel("");
    setErro(null);

    const form = new FormData();
    form.append("file", file);

    try {
      const res = await fetch("http://localhost:8080/image/upload", {
        method: "POST",
        body: form,
      });

      if (!res.ok) {
        setErro("Não foi possível analisar a imagem. Tente novamente.");
        return;
      }

      const json = await res.json();
      setData(json);

    } catch (err) {
      setErro("Não foi possível conectar ao servidor. Verifique se o backend está rodando.");
    } finally {
      setLoadingData(false);
    }
  }

  async function handleDetectarRostos() {
    if (!file) return;

    setLoadingFace(true);
    setData(null);
    setProcessedImage(null);
    setProcessedLabel("");
    setErro(null);

    const form = new FormData();
    form.append("file", file);

    try {
      const res = await fetch("http://localhost:8080/image/upload-with-face", {
        method: "POST",
        body: form,
      });

      if (!res.ok) {
        setErro("Não foi possível processar a imagem. Tente novamente.");
        return;
      }

      const blob = await res.blob();
      const imageUrl = URL.createObjectURL(blob);
      setProcessedImage(imageUrl);
      setProcessedLabel("Rostos marcados pelo OpenCV");

    } catch (err) {
      setErro("Não foi possível conectar ao servidor..");
    } finally {
      setLoadingFace(false);
    }
  }

  async function handleBorrarRostos() {
    if (!file) return;

    setLoadingBlur(true);
    setData(null);
    setProcessedImage(null);
    setProcessedLabel("");
    setErro(null);

    const form = new FormData();
    form.append("file", file);

    try {
      const res = await fetch("http://localhost:8080/image/blur-faces", {
        method: "POST",
        body: form,
      });

      if (!res.ok) {
        setErro("Não foi possível aplicar o borrão. Tente novamente.");
        return;
      }

      const blob = await res.blob();
      const imageUrl = URL.createObjectURL(blob);
      setProcessedImage(imageUrl);
      setProcessedLabel("Rostos anonimizados pelo OpenCV");

    } catch (err) {
      setErro("Não foi possível conectar ao servidor..");
    } finally {
      setLoadingBlur(false);
    }
  }

  function handleDownload() {
    if (!processedImage) return;

    const link = document.createElement("a");
    link.href = processedImage;
    link.download = "resultado.jpg";
    link.click();
  }

  function getFaceMessage() {
    if (data.faces == 0) return "Nenhum rosto encontrado";
    if (data.faces == 1) return "1 pessoa detectada";
    return data.faces + " pessoas detectadas";
  }

  const isLoading = loadingData || loadingFace || loadingBlur;

  return (
    <div className="app">

      <header className="header">
        <div className="header-dot" />
        <h1>Detecção de <span>Rostos</span></h1>
      </header>
      <main className="main">
        <div className="painel">
          <span className="painel-label">Entrada</span>

          {erro && (
            <div className="erro-box">
              <span>{erro}</span>
            </div>
          )}
          {!preview && (
            <div className="upload">
              <input type="file" accept="image/*" onChange={handleFileChange} />
              <p><strong>Clique ou arraste</strong> uma imagem aqui</p>
              <p>PNG, JPG, WEBP — máx. 10MB</p>
            </div>
          )}

          {preview && (
            <div className="visualizar-wrapper">
              <img src={preview} alt="visualizar" />
              <div className="nome-arquivo">{file.name}</div>
            </div>
          )}

          {preview && (
            <div className="upload-acao">
              <div className="upload upload-small">
                <input type="file" accept="image/*" onChange={handleFileChange} />
                <p><strong>Trocar imagem</strong></p>
              </div>
              <button className="btn btn-danger" onClick={handleLimpar}>
                Limpar
              </button>
            </div>
          )}

          <div className="btn-group">
            <button className="btn btn-primary" onClick={handleUpload} disabled={!file || isLoading}>
              {loadingData && <div className="spinner"/>}
              {loadingData ? "Analisando..." : "Ver dados"}
            </button>

            <button className="btn btn-primary" onClick={handleDetectarRostos} disabled={!file || isLoading}>
              {loadingFace && <div className="spinner" />}
              {loadingFace ? "Processando..." : "Detectar rostos"}
            </button>

            <button className="btn btn-primary btn-full" onClick={handleBorrarRostos} disabled={!file || isLoading}>
              {loadingBlur && <div className="spinner" />}
              {loadingBlur ? "Aplicando borrão..." : "Borrar rostos"}
            </button>
          </div>
        </div>

        <div className="painel">
          <span className="painel-label">Resultado</span>
          {!isLoading && !data && !processedImage && (
            <div className="estado-vazio">
              <p>Os resultados aparecerão aqui</p>
            </div>
          )}

          {isLoading && (
            <div className="loading">
              <div className="spinner" />
              Processando imagem...
            </div>
          )}

          {!loadingData && data && (
            <div className="resultado-wrapper">
              <div className="face-contador">
                <div className="face-contador-numero">{data.faces}</div>
                <div>
                  <div className="face-contador-label">Rostos detectados</div>
                  <div className="face-contador-desc">{getFaceMessage()}</div>
                </div>
              </div>

              <div className="meta-grid">
                <div className="meta-item">
                  <div className="meta-item-label">Arquivo</div>
                  <div className="meta-item-valor">{data.name}</div>
                </div>
                <div className="meta-item">
                  <div className="meta-item-label">Tamanho</div>
                  <div className="meta-item-valor">{data.size} KB</div>
                </div>
                <div className="meta-item">
                  <div className="meta-item-label">Largura</div>
                  <div className="meta-item-valor">{data.width} px</div>
                </div>
                <div className="meta-item">
                  <div className="meta-item-label">Altura</div>
                  <div className="meta-item-valor">{data.height} px</div>
                </div>
              </div>
            </div>
          )}

          {!loadingFace && !loadingBlur && processedImage && (
            <div className="processado-wrapper">
              <img src={processedImage} alt="Resultado" />
              <div className="processado-footer">
                <div className="processado-label">
                  <div className="processado-dot" />
                  {processedLabel}
                </div>
                <button className="btn btn-download" onClick={handleDownload}>
                  Baixar imagem
                </button>
              </div>
            </div>
          )}
        </div>

      </main>
    </div>
  );
}