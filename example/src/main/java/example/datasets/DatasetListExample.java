package example.datasets;

import java.util.Collections;

import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.dataset.ListDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetResp;
import com.newcoze.openapi.client.dataset.model.Dataset;
import com.newcoze.openapi.client.dataset.model.DatasetRef;
import com.newcoze.openapi.service.service.NewcozeAPI;

import example.example_utils.Utils;

public class DatasetListExample {
  public static void main(String[] args) {
    NewcozeAPI client = Utils.getNewcozeAPIFromEnv();
    PageResp<Dataset> page =
        client.datasets().list(ListDatasetReq.builder().pageNum(1).pageSize(20).build());
    for (Dataset ds : page.getItems()) {
      System.out.println(ds.getDatasetID() + " - " + ds.getName());
      RetrieveDatasetResp ret =
          client
              .datasets()
              .retrieve(
                  RetrieveDatasetReq.builder()
                      .datasets(
                          Collections.singletonList(
                              DatasetRef.builder()
                                  .datasetId(ds.getDatasetID())
                                  .version("latest")
                                  .build()))
                      .query("quick start")
                      .searchType("hybrid")
                      .topK(5)
                      .build());
      System.out.println("Chunks: " + ret.getChunks().size());
    }
    client.shutdownExecutor();
  }
}
