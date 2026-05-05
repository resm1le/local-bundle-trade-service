package cn.localbundle.trade.domain.trade.service.rule;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class TradeRuleChainBuilderTest {

    @Test
    void should_apply_handlers_in_order() throws Exception {
        List<String> trace = new ArrayList<>();

        TradeRuleChain<String, List<String>, String> chain = TradeRuleChainBuilder.build(
                new TraceHandler("first"),
                new TraceHandler("second"),
                new EndTraceHandler("third")
        );

        String result = chain.apply("ok", trace);

        Assertions.assertEquals("done", result);
        Assertions.assertEquals(3, trace.size());
        Assertions.assertEquals("first", trace.get(0));
        Assertions.assertEquals("second", trace.get(1));
        Assertions.assertEquals("third", trace.get(2));
    }

    private static class TraceHandler extends AbstractTradeRuleHandler<String, List<String>, String> {

        private final String value;

        private TraceHandler(String value) {
            this.value = value;
        }

        @Override
        public String apply(String command, List<String> context) throws Exception {
            context.add(value);
            return next(command, context);
        }
    }

    private static class EndTraceHandler extends AbstractTradeRuleHandler<String, List<String>, String> {

        private final String value;

        private EndTraceHandler(String value) {
            this.value = value;
        }

        @Override
        public String apply(String command, List<String> context) {
            context.add(value);
            return "done";
        }
    }

}

