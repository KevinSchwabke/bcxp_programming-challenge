/**
 * The root package containing the entry point {@link de.bcxp.challenge.App} and the resource
 * files.
 *
 * <p>The code is organized as ports and adapters, with one package per concern:
 * <ul>
 *     <li>{@link de.bcxp.challenge.weather}: business code of the weather subtask (domain
 *     record, mapper, analysis)</li>
 *     <li>{@link de.bcxp.challenge.countries}: business code of the countries subtask (domain
 *     record, mapper, number parser, analysis)</li>
 *     <li>{@link de.bcxp.challenge.input}: port for reading data, independent of the format</li>
 *     <li>{@link de.bcxp.challenge.input.csv}: adapter that reads CSV resources</li>
 *     <li>{@link de.bcxp.challenge.analysis}: port for evaluation rules</li>
 *     <li>{@link de.bcxp.challenge.task}: the flow shared by all subtasks</li>
 *     <li>{@link de.bcxp.challenge.output}: port for presenting results, with a console
 *     adapter</li>
 * </ul>
 *
 * <p>{@link de.bcxp.challenge.App} is the composition root and the only class that knows the
 * concrete implementations. Business code depends only on the ports, never on adapters.
 */
package de.bcxp.challenge;
