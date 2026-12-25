package com.ttj.ai.config;


import com.ttj.ai.store.MongoChatMemoryStore;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class ChatAssistantConfig {
   @Autowired
   private MongoChatMemoryStore mongoChatMemoryStore;
  @Bean
    public ChatMemoryProvider chatMemoryProvider(){
      return memoryId -> MessageWindowChatMemory
              .builder()
              .id(memoryId)
              .maxMessages(6)
//              .chatMemoryStore(new InMemoryChatMemoryStore())
              .chatMemoryStore(mongoChatMemoryStore)
              .build();
  }



  @Bean
    ContentRetriever contentRetriever(){
      // 1. 读取文档
      Document document1 = FileSystemDocumentLoader.loadDocument("C:/Users/84323/Desktop/rag/rag.txt");
      Document document2 = FileSystemDocumentLoader.loadDocument("C:/Users/84323/Desktop/rag/rag2.txt");
      Document document3 = FileSystemDocumentLoader.loadDocument("C:/Users/84323/Desktop/rag/rag3.txt");
      List<Document> documents = Arrays.asList(document1,document2,document3);

      //  使用内存向量存储
      InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

      //  使用默认的文档分割器
      EmbeddingStoreIngestor.ingest(documents,embeddingStore);

      //  从嵌入存储，里检索和查询
      return EmbeddingStoreContentRetriever.from(embeddingStore);
  }
}
