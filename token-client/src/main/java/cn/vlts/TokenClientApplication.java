package cn.vlts;

import com.alibaba.csp.sentinel.init.InitFunc;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author throwable
 * @version v1
 * @description
 * @since 2025/8/18 00:49
 */
@SpringBootApplication
public class TokenClientApplication implements ApplicationRunner {

    @Autowired
    private ObjectProvider<List<InitFunc>> initFuncProvider;

    public static void main(String[] args) {
        SpringApplication.run(TokenClientApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        List<InitFunc> initFuncList = initFuncProvider.getIfAvailable();
        if (!CollectionUtils.isEmpty(initFuncList)) {
            for (InitFunc initFunc : initFuncList) {
                initFunc.init();
            }
        }
    }
}
