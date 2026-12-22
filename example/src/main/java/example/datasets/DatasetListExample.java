package example.datasets;

import java.util.Collections;

import com.coze.openapi.client.common.pagination.PageResp;
import com.coze.openapi.client.dataset.ListDatasetReq;
import com.coze.openapi.client.dataset.RetrieveDatasetReq;
import com.coze.openapi.client.dataset.RetrieveDatasetResp;
import com.coze.openapi.client.dataset.model.Dataset;
import com.coze.openapi.service.service.CozeAPI;

import example.example_utils.Utils;

public class DatasetListExample {
  public static void main(String[] args) {
    CozeAPI coze = Utils.getCozeAPIFromEnv();
    PageResp<Dataset> page = coze.datasets().list(ListDatasetReq.builder().pageNum(1).pageSize(20).build());
    for (Dataset ds : page.getItems()) {
      System.out.println(ds.getDatasetID() + " - " + ds.getName());
      RetrieveDatasetResp ret =
          coze.datasets()
              .retrieve(
                  RetrieveDatasetReq.builder()
                      .datasetIDs(Collections.singletonList(ds.getDatasetID()))
                      .query("quick start")
                      .searchType("hybrid")
                      .topK(5)
                      .build());
      System.out.println("Chunks: " + ret.getChunks().size());
    }
    coze.shutdownExecutor();
  }
}
