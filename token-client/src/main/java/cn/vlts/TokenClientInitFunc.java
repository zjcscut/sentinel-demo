package cn.vlts;

import com.alibaba.csp.sentinel.cluster.ClusterStateManager;
import com.alibaba.csp.sentinel.cluster.client.config.ClusterClientAssignConfig;
import com.alibaba.csp.sentinel.cluster.client.config.ClusterClientConfig;
import com.alibaba.csp.sentinel.cluster.client.config.ClusterClientConfigManager;
import com.alibaba.csp.sentinel.datasource.ReadableDataSource;
import com.alibaba.csp.sentinel.datasource.nacos.NacosDataSource;
import com.alibaba.csp.sentinel.init.InitFunc;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.nacos.api.PropertyKeyConst;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Properties;

/**
 * @author throwable
 * @version v1
 * @description
 * @since 2025/8/17 23:03
 */
@Component
public class TokenClientInitFunc implements InitFunc {

    private static final String CLIENT_CONFIG_DATA_ID_SUFFIX = "-cluster-client-config";

    private static final String CLIENT_TRANSPORT_DATA_ID_SUFFIX = "-cluster-client-transport-config";

    private static final String FLOW_DATA_ID_SUFFIX = "-flow-rules";

    private static final String PARAM_FLOW_DATA_ID_SUFFIX = "-param-rules";

    @Autowired
    private TokenServerProperties tokenServerProperties;

    @Value("${spring.application.name}")
    private String appName;

    @Override
    public void init() throws Exception {
        String configDataId = appName + CLIENT_CONFIG_DATA_ID_SUFFIX;
        String flowDataId = appName + FLOW_DATA_ID_SUFFIX;
        String paramDataId = appName + PARAM_FLOW_DATA_ID_SUFFIX;
        String transportDataId = appName + CLIENT_TRANSPORT_DATA_ID_SUFFIX;
        String groupId = tokenServerProperties.getNacosGroupId();
        Properties properties = new Properties();
        properties.put(PropertyKeyConst.SERVER_ADDR, tokenServerProperties.getNacosServerAddr());
        properties.put(PropertyKeyConst.NAMESPACE, tokenServerProperties.getNacosNamespace());
        if (StringUtils.hasLength(tokenServerProperties.getNacosUsername())) {
            properties.put(PropertyKeyConst.USERNAME, tokenServerProperties.getNacosUsername());
        }
        if (StringUtils.hasLength(tokenServerProperties.getNacosPassword())) {
            properties.put(PropertyKeyConst.PASSWORD, tokenServerProperties.getNacosPassword());
        }
        ReadableDataSource<String, List<FlowRule>> ruleSource = new NacosDataSource<>(properties, groupId,
                flowDataId, source -> JSON.parseObject(source, new TypeReference<List<FlowRule>>() {
        }));
        FlowRuleManager.register2Property(ruleSource.getProperty());

        ReadableDataSource<String, List<ParamFlowRule>> paramRuleSource = new NacosDataSource<>(properties, groupId,
                paramDataId, source -> JSON.parseObject(source, new TypeReference<List<ParamFlowRule>>() {
        }));
        ParamFlowRuleManager.register2Property(paramRuleSource.getProperty());

        ReadableDataSource<String, ClusterClientConfig> clientConfigDs = new NacosDataSource<>(properties, groupId,
                configDataId, source -> JSON.parseObject(source, new TypeReference<ClusterClientConfig>() {
        }));
        ClusterClientConfigManager.registerClientConfigProperty(clientConfigDs.getProperty());

        ReadableDataSource<String, ClusterClientAssignConfig> transportConfigDs = new NacosDataSource<>(properties,
                groupId,
                transportDataId,
                source -> JSON.parseObject(source, new TypeReference<ClusterClientAssignConfig>() {
                }));
        ClusterClientConfigManager.registerServerAssignProperty(transportConfigDs.getProperty());

        ClusterStateManager.applyState(ClusterStateManager.CLUSTER_CLIENT);
    }
}
