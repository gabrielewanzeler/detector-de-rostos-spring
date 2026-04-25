# Detecção de rostos

Sistema de detecção de rostos em imagens, desenvolvido com Java/Spring no backend e React no frontend. O processamento é feito com OpenCV usando o algoritmo Haar Cascade.

---

## O que o sistema faz

- Analisa uma imagem e retorna quantos rostos foram detectados, junto com os dados do arquivo
- Destaca os rostos encontrados desenhando retângulos verdes sobre eles
- Anonimiza os rostos detectados
- Permite baixar a imagem processada

---

## Tecnologias

**Backend**
- Java 17
- Spring Boot
- OpenCV 4.12 (Classificador Haar Cascade)

**Frontend**
- React

---

## Estrutura do projeto

```
detector-de-rostos-spring/
├── frontend/               # front feito em React
└── object-detection-api/   # Spring Boot
```

---

### Como rodar localmente

#### Pré-requisitos

- Java 17+
- Node.js 18+
- OpenCV instalado

#### Backend

1. Abra a pasta `object-detection-api`
2. Em `src/main/resources/application.properties`, ajuste o caminho da DLL do OpenCV:
```properties
opencv.dll.path=C:/caminho/para/opencv_java4120.dll
```
3. Execute a classe `ObjectDetectionApiApplication`

A API ficará disponível em `http://localhost:8080`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

O frontend ficará disponível em `http://localhost:5173`
