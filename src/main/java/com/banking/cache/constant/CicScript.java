package com.banking.cache.constant;

import org.springframework.data.redis.core.script.RedisScript;

import java.util.List;

public class CicScript {
    public static final RedisScript<String> BUSINESS_CHECK_SCRIPT =
            RedisScript.of("""
        
        local posted =
            tonumber(redis.call('HGET', KEYS[1], 'posted') or '0')

        local pending =
            tonumber(redis.call('HGET', KEYS[1], 'pending') or '0')


        local dailySpent =
            tonumber(redis.call('HGET', KEYS[1], 'dailySpent') or '0')


        local dailyLimit =
            tonumber(redis.call('HGET', KEYS[1], 'dailyLimit') or '0')


        local txnLimit =
            tonumber(redis.call('HGET', KEYS[1], 'txnLimit') or '0')


        local status =
            redis.call('HGET', KEYS[1], 'status')


        local amount =
            tonumber(ARGV[1])


        if status ~= 'ACTIVE' then

            return cjson.encode({
                decision="REJECT",
                reason="ACCOUNT_BLOCKED"
            })

        end


        if amount > txnLimit then

            return cjson.encode({
                decision="REJECT",
                reason="TXN_LIMIT_EXCEEDED"
            })

        end


        if dailySpent + amount > dailyLimit then

            return cjson.encode({
                decision="REJECT",
                reason="DAILY_LIMIT_EXCEEDED"
            })

        end


        local available =
            posted - pending


        if available < amount then

            return cjson.encode({
                decision="REJECT",
                reason="INSUFFICIENT_BALANCE"
            })

        end


        return cjson.encode({
            decision="ALLOW",
            remainingBalance=tostring(
                available - amount
            )
        })


        """,
                    String.class);
}