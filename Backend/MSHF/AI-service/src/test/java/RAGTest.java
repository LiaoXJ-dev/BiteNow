import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

public class RAGTest {



    @Test
    public void testReadDocument(){
        //  使用FileSystemDocumentLoader读取目录下的知识库
        Document document = FileSystemDocumentLoader.loadDocument("C:/Users/84323/Desktop/rag/rag.txt");
        System.out.println(document.text());

    }


    @Test
    public void testDocument(){

        Document document = FileSystemDocumentLoader.loadDocument("C:/Users/84323/Desktop/rag/rag.txt");

        //  暂时使用基于内存的存储
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        // 1.分割文档： 默认使用递归分割器
        //

        //  3.将原始文本和向量存储到向量数据库中，(InmemoryEmbeddingstore)
        EmbeddingStoreIngestor.ingest(document,embeddingStore);


        System.out.println(embeddingStore);
        //  查看向量数据库内容
    }
}
