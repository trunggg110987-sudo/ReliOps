package com.smarthomerentalplatform.model.response;

import java.math.BigDecimal;
import java.time.YearMonth;

public record IncomeMonthResponse(YearMonth month, BigDecimal income) {
}
