package es.gossan.be.system.lucene.business;

import java.io.File;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.apache.lucene.util.Version;

import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IncidenciaFieldsLuceneDocument;

public class DeleteIncidenceLuceneRunnableImpl implements Runnable {
    private static final Logger logger = Logger.getLogger(DeleteIncidenceLuceneRunnableImpl.class);

    private File pathDirectory;
    private IncidenciasPasosSPDTO incidence;

    public DeleteIncidenceLuceneRunnableImpl(File pathDirectory, IncidenciasPasosSPDTO incidence) {
        super();
        this.pathDirectory = pathDirectory;
        this.incidence = incidence;
    }

    @Override
    public void run() {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory,
                        new IndexWriterConfig(Version.LUCENE_41, new SimpleAnalyzer(Version.LUCENE_41)))) {

            MultiFieldQueryParser queryParser = new MultiFieldQueryParser(Version.LUCENE_41,
                    new String[] { IncidenciaFieldsLuceneDocument.ID.name() }, new StandardAnalyzer(Version.LUCENE_41));
            queryParser.setPhraseSlop(0);
            queryParser.setLowercaseExpandedTerms(true);
            Query query = queryParser.parse(incidence.getIncidencia().getId().toString());

            indexWriter.deleteDocuments(query);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

}
