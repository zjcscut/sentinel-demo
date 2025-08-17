package cn.vlts;

import com.alibaba.csp.sentinel.cluster.server.ClusterTokenServer;
import com.alibaba.csp.sentinel.cluster.server.SentinelDefaultTokenServer;
import com.alibaba.csp.sentinel.init.InitFunc;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author throwable
 * @version v1
 * @description
 * @since 2025/8/17 23:02
 */
@Component
public class TokenServerStartup implements ApplicationRunner {

    @Autowired
    private ObjectProvider<List<InitFunc>> initFuncProvider;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        List<InitFunc> initFuncList = initFuncProvider.getIfAvailable();
        if (!CollectionUtils.isEmpty(initFuncList)) {
            for (InitFunc initFunc : initFuncList) {
                initFunc.init();
            }
        }
        ClusterTokenServer tokenServer = new SentinelDefaultTokenServer();
        tokenServer.start();
    }
}
