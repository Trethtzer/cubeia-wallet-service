package com.silesbonilla.walletservice.model;

import java.math.BigDecimal;

public record Balance(String currency, BigDecimal balance) {}
