package example.datasets;

import com.newcoze.openapi.client.common.pagination.PageResp;
import com.newcoze.openapi.client.dataset.ListDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetReq;
import com.newcoze.openapi.client.dataset.RetrieveDatasetResp;
import com.newcoze.openapi.client.dataset.model.Dataset;
import com.newcoze.openapi.client.dataset.model.RetrievalSetting;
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
                      .knowledgeID(ds.getDatasetID())
                      .version("latest")
                      .query("quick start")
                      .retrievalSetting(RetrievalSetting.builder().topK(5).build())
                      .searchType("hybrid")
                      .build());
      System.out.println("Records: " + (ret.getRecords() != null ? ret.getRecords().size() : 0));
    }
    client.shutdownExecutor();
  }
}
