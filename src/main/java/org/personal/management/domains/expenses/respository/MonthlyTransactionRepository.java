package org.personal.management.domains.expenses.respository;

import org.personal.management.models.MonthlyTransaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MonthlyTransactionRepository
        extends MongoRepository<MonthlyTransaction, String> {

    List<MonthlyTransaction> findByMonthId(String monthId);
    Optional<MonthlyTransaction> findByGroupKey(String groupKey);

    @Query("{'monthId':{$regex:/?0/}}")
    List<MonthlyTransaction> findByYearSuffix(String yearSuffix);
}

