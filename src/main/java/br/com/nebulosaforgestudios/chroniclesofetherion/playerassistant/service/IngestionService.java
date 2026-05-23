package br.com.nebulosaforgestudios.chroniclesofetherion.playerassistant.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class IngestionService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);
    private final VectorStore vectorStore;

    @Value("classpath:/docs/*.pdf")
    private Resource[] resources;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) throws Exception {
        TextSplitter textSplitter = TokenTextSplitter.builder().build();

        for (Resource resource : resources) {
            var pdfReader = new PagePdfDocumentReader(resource);
            var documents = textSplitter.apply(pdfReader.get());

            vectorStore.add(documents);

            log.info("Loaded document: {}", resource.getFilename());
        }

        log.info("VectorStore loaded with all documents!");

    }

}
