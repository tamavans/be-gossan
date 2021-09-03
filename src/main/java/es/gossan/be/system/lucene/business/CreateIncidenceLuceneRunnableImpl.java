package es.gossan.be.system.lucene.business;

import java.nio.file.Path;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;

public class CreateIncidenceLuceneRunnableImpl implements Runnable {

    private static final Logger logger = Logger.getLogger(CreateIncidenceLuceneRunnableImpl.class);

    private Path pathDirectory;
    private IncidenciasPasosSPDTO incidence;

    public CreateIncidenceLuceneRunnableImpl(Path pathDirectory, IncidenciasPasosSPDTO incidence) {
        super();
        this.pathDirectory = pathDirectory;
        this.incidence = incidence;
    }

    @Override
    public void run() {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {

            indexWriter.addDocument(LuceneParserIncidence.get.documentFromIncidence(incidence));
            indexWriter.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
