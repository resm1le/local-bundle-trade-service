package cn.localbundle.trade.trigger.http;

import cn.localbundle.trade.api.dto.NotifyRequestDTO;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/test/")
public class TestApiClientController {

    /**
     * Mock HTTP callback used for local verification and integration testing.
     */
    @RequestMapping(value = "team_order_notify", method = RequestMethod.POST)
    public String receiveTeamOrderNotify(@RequestBody NotifyRequestDTO notifyRequestDTO) {
        log.info("mock notify callback payload:{}", JSON.toJSONString(notifyRequestDTO));
        return "success";
    }
}
