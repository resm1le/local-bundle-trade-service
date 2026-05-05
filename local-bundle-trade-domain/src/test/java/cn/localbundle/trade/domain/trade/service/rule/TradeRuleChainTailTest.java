package cn.localbundle.trade.domain.trade.service.rule;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TradeRuleChainTailTest {

    @Test
    void should_fail_fast_when_chain_is_broken() {
        TradeRuleChain<String, StringBuilder, String> chain = TradeRuleChainBuilder.build(new BrokenHandler());

        IllegalStateException exception = Assertions.assertThrows(IllegalStateException.class,
                () -> chain.apply("ok", new StringBuilder()));

        Assertions.assertEquals("trade rule chain is not completed", exception.getMessage());
    }

    private static class BrokenHandler extends AbstractTradeRuleHandler<String, StringBuilder, String> {

        @Override
        public String apply(String command, StringBuilder context) throws Exception {
            return next(command, context);
        }
    }

}

