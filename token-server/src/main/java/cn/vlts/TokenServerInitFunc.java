package cn.vlts;

import com.alibaba.csp.sentinel.cluster.flow.rule.ClusterFlowRuleManager;
import com.alibaba.csp.sentinel.cluster.flow.rule.ClusterParamFlowRuleManager;
import com.alibaba.csp.sentinel.cluster.server.config.ClusterServerConfigManager;
import com.alibaba.csp.sentinel.cluster.server.config.ServerTransportConfig;
import com.alibaba.csp.sentinel.datasource.ReadableDataSource;
import com.alibaba.csp.sentinel.datasource.nacos.NacosDataSource;
import com.alibaba.csp.sentinel.init.InitFunc;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.nacos.api.PropertyKeyConst;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * @author throwable
 * @version v1
 * @description
 * @since 2025/8/17 23:03
 */
@Component
public class TokenServerInitFunc implements InitFunc {

    private static final String NAMESPACE_SET_DATA_ID = "token-server-namespace-set";

    private static final String SERVER_TRANSPORT_DATA_ID = "token-server-transport-config";

    private static final String FLOW_DATA_ID_SUFFIX = "-flow-rules";

    private static final String PARAM_FLOW_DATA_ID_SUFFIX = "-param-rules";

    @Autowired
    private TokenServerProperties tokenServerProperties;

    @Override
    public void init() throws Exception {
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

        // Register cluster flow rule property supplier which creates data source by namespace.
        ClusterFlowRuleManager.setPropertySupplier(namespace -> {
            ReadableDataSource<String, List<FlowRule>> ds = new NacosDataSource<>(
                    properties,
                    groupId,
                    namespace + FLOW_DATA_ID_SUFFIX,
                    source -> JSON.parseObject(source, new TypeReference<List<FlowRule>>() {
                    }));
            return ds.getProperty();
        });

        // Register cluster parameter flow rule property supplier.
        ClusterParamFlowRuleManager.setPropertySupplier(namespace -> {
            ReadableDataSource<String, List<ParamFlowRule>> ds = new NacosDataSource<>(
                    properties,
                    groupId,
                    namespace + PARAM_FLOW_DATA_ID_SUFFIX,
                    source -> JSON.parseObject(source, new TypeReference<List<ParamFlowRule>>() {
                    }));
            return ds.getProperty();
        });

        // Server namespace set (scope) data source.
        ReadableDataSource<String, Set<String>> namespaceDs = new NacosDataSource<>(
                properties,
                groupId,
                NAMESPACE_SET_DATA_ID, source -> JSON.parseObject(source, new TypeReference<Set<String>>() {
        }));
        ClusterServerConfigManager.registerNamespaceSetProperty(namespaceDs.getProperty());

        // Server transport configuration data source.
        ReadableDataSource<String, ServerTransportConfig> transportConfigDs = new NacosDataSource<>(
                properties,
                groupId,
                SERVER_TRANSPORT_DATA_ID,
                source -> JSON.parseObject(source, new TypeReference<ServerTransportConfig>() {
                }));
        ClusterServerConfigManager.registerServerTransportProperty(transportConfigDs.getProperty());
    }
}
