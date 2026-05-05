package cn.localbundle.trade.trigger.http;

import cn.localbundle.trade.api.IDCCService;
import cn.localbundle.trade.api.response.Response;
import cn.localbundle.trade.infrastructure.dcc.DCCService;
import cn.localbundle.trade.types.enums.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping(DCCController.DEAL_PREFIX)
public class DCCController implements IDCCService {

    public static final String DEAL_PREFIX = "/api/v1/deal/config/";

    @Resource
    private DCCService dccService;

    @RequestMapping(value = "update_config", method = RequestMethod.GET)
    @Override
    public Response<Boolean> updateConfig(@RequestParam String key, @RequestParam String value) {
        try {
            log.info("update local config key:{} value:{}", key, value);
            dccService.updateConfig(key, value);
            return Response.<Boolean>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .build();
        } catch (Exception e) {
            log.error("update local config error key:{} value:{}", key, value, e);
            return Response.<Boolean>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .build();
        }
    }

}

