/**
 * Port for reading data, independent of the data format.
 *
 * <p>{@link de.bcxp.challenge.input.DataSource} provides domain records,
 * {@link de.bcxp.challenge.input.DataRecord} represents one flat record by column name, and
 * {@link de.bcxp.challenge.input.RecordMapper} converts it into a domain record. Errors are
 * reported as unchecked {@link de.bcxp.challenge.input.DataSourceException}s.
 *
 * <p>Other formats such as JSON or a web service are added as further adapters implementing
 * these interfaces.
 */
package de.bcxp.challenge.input;
