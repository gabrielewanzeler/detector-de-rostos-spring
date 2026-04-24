package com.gabriele.object_detection_api.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;

import javax.imageio.ImageIO;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.core.MatOfRect;
import org.opencv.core.Point;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.gabriele.object_detection_api.dto.ImageResponse;

@Service
public class FaceDetectionService {

    // retorna os dados da imagem e a quantidade de rostos detectados
    public ImageResponse analisarImagem(MultipartFile arquivo) throws Exception {
        byte[] bytes = arquivo.getBytes();

        BufferedImage buffered = ImageIO.read(new ByteArrayInputStream(bytes));
        if (buffered == null) {
            throw new RuntimeException("Formato de imagem não suportado.");
        }

        String nome = arquivo.getOriginalFilename();
        long tamanho = arquivo.getSize() / 1024;
        int largura = buffered.getWidth();
        int altura = buffered.getHeight();
        File arquivoTemp = File.createTempFile("upload_", ".tmp");
        arquivoTemp.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(arquivoTemp)) {
            fos.write(bytes);
        }

        Mat imagem = Imgcodecs.imread(arquivoTemp.getAbsolutePath());
        if (imagem.empty()) {
            throw new RuntimeException("Não foi possível carregar a imagem enviada.");
        }

        var resource = getClass().getClassLoader().getResource("haarcascade.xml");
        if (resource == null) {
            throw new RuntimeException("Arquivo haarcascade.xml não encontrado em resources.");
        }

        String xmlPath = new File(resource.toURI()).getAbsolutePath();
        CascadeClassifier detector = new CascadeClassifier(xmlPath);
        if (detector.empty()) {
            throw new RuntimeException("Falha ao carregar o CascadeClassifier.");
        }

        Mat cinza = new Mat();
        Imgproc.cvtColor(imagem, cinza, Imgproc.COLOR_BGR2GRAY);

        MatOfRect deteccoes = new MatOfRect();
        detector.detectMultiScale(cinza, deteccoes, 1.1, 5, 0, new Size(30, 30), new Size());
        int rostos = deteccoes.toArray().length;

        return new ImageResponse(nome, tamanho, largura, altura, rostos);
    }

    // retorna imagem com os rostos borrados
    public byte[] borrarRostos(byte[] bytes) throws Exception {
        File arquivoTemp = File.createTempFile("upload_", ".tmp");
        arquivoTemp.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(arquivoTemp)) {
            fos.write(bytes);
        }

        Mat imagem = Imgcodecs.imread(arquivoTemp.getAbsolutePath());
        if (imagem.empty()) {
            throw new RuntimeException("Não foi possível carregar a imagem enviada.");
        }

        var resource = getClass().getClassLoader().getResource("haarcascade.xml");
        if (resource == null) {
            throw new RuntimeException("Arquivo haarcascade.xml não encontrado em resources.");
        }

        String xmlPath = new File(resource.toURI()).getAbsolutePath();
        CascadeClassifier detector = new CascadeClassifier(xmlPath);
        if (detector.empty()) {
            throw new RuntimeException("Falha ao carregar o CascadeClassifier.");
        }

        Mat cinza = new Mat();
        Imgproc.cvtColor(imagem, cinza, Imgproc.COLOR_BGR2GRAY);
        MatOfRect deteccoes = new MatOfRect();
        detector.detectMultiScale(cinza, deteccoes, 1.1, 5, 0, new Size(30, 30), new Size());

        for (Rect rect : deteccoes.toArray()) {
            Mat rosto = imagem.submat(rect);
            Imgproc.GaussianBlur(rosto, rosto, new Size(99, 99), 30);
        }

        MatOfByte buffer = new MatOfByte();
        Imgcodecs.imencode(".jpg", imagem, buffer);
        return buffer.toArray();
    }

    // Retorna a imagem com retângulos desenhados ao redor dos rostos detectados
    public byte[] detectarEDesenharRostos(byte[] bytes) throws Exception {
        File arquivoTemp = File.createTempFile("upload_", ".tmp");
        arquivoTemp.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(arquivoTemp)) {
            fos.write(bytes);
        }

        Mat imagem = Imgcodecs.imread(arquivoTemp.getAbsolutePath());
        if (imagem.empty()) {
            throw new RuntimeException("Não foi possível carregar a imagem enviada.");
        }

        var resource = getClass().getClassLoader().getResource("haarcascade.xml");
        if (resource == null) {
            throw new RuntimeException("Arquivo haarcascade.xml não encontrado em resources.");
        }

        String xmlPath = new File(resource.toURI()).getAbsolutePath();
        CascadeClassifier detector = new CascadeClassifier(xmlPath);
        if (detector.empty()) {
            throw new RuntimeException("Falha ao carregar o CascadeClassifier.");
        }

        Mat cinza = new Mat();
        Imgproc.cvtColor(imagem, cinza, Imgproc.COLOR_BGR2GRAY);
        MatOfRect deteccoes = new MatOfRect();
        detector.detectMultiScale(cinza, deteccoes, 1.1, 5, 0, new Size(30, 30), new Size());

        for (Rect rect : deteccoes.toArray()) {
            Imgproc.rectangle(
                imagem,
                new Point(rect.x, rect.y),
                new Point(rect.x + rect.width, rect.y + rect.height),
                new Scalar(0, 255, 0),
                3
            );
        }

        MatOfByte buffer = new MatOfByte();
        Imgcodecs.imencode(".jpg", imagem, buffer);
        return buffer.toArray();
    }
}