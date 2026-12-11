package de.bcxp.challenge.analysis;

import java.util.List;

/**
 * Evaluates a list of domain records and computes a result from them.
 *
 * <p>Implementations are interchangeable strategies: each one encapsulates a single evaluation
 * rule and knows nothing about where the records come from or how the result is presented.
 *
 * @param <T> the type of the analyzed records
 * @param <R> the type of the result
 */
public interface Analysis<T, R>
{

    /**
     * Analyzes the given records.
     *
     * @param records the records to analyze; implementations must not modify the list
     * @return the result of the analysis
     */
    R analyze(List<T> records);
}
