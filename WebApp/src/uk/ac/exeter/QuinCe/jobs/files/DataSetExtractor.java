package uk.ac.exeter.QuinCe.jobs.files;

import java.sql.Connection;
import java.util.List;
import java.util.Set;

import uk.ac.exeter.QuinCe.data.Dataset.Coordinate;
import uk.ac.exeter.QuinCe.data.Dataset.DataSet;
import uk.ac.exeter.QuinCe.data.Dataset.GeoBounds;
import uk.ac.exeter.QuinCe.data.Dataset.NewSensorValues;
import uk.ac.exeter.QuinCe.data.Dataset.SensorValue;
import uk.ac.exeter.QuinCe.data.Files.DataFile;
import uk.ac.exeter.QuinCe.data.Instrument.FileDefinition;
import uk.ac.exeter.QuinCe.data.Instrument.Instrument;
import uk.ac.exeter.QuinCe.data.Instrument.DataFormats.PositionException;

/**
 * A data extraction worker implementation, used by {@link ExtractDataSetJob}.
 */
public abstract class DataSetExtractor {

  protected Set<DataFile> usedFiles = null;

  protected NewSensorValues sensorValues = null;

  protected GeoBounds geoBounds = null;

  /**
   * Perform the extraction work on the supplied {@link DataSet}.
   *
   * @param conn
   *          A database connection.
   * @param instrument
   *          The {@link Insturment} to which the {@link DataSet} belongs.
   * @param dataSet
   *          The {@link DataSet} to be processed.
   */
  public abstract void extract(Connection conn, Instrument instrument,
    DataSet dataSet) throws Exception;

  /**
   * Retrieve the source {@link DataFiles} which are used in the
   * {@link DataSet}.
   *
   * @return The used files.
   */
  public Set<DataFile> getUsedFiles() {
    return usedFiles;
  }

  /**
   * Get the extracted {@link SensorValue}s.
   *
   * @return The sensor values.
   */
  public NewSensorValues getSensorValues() {
    return sensorValues;
  }

  public abstract String getJobName();

  /**
   * Get the geographical bounds of the dataset.
   *
   * <p>
   * May be null if the dataset contains no geographical data.
   * </p>
   *
   * @return The bounds.
   */
  public GeoBounds getGeoBounds() {
    return geoBounds;
  }

  /**
   * Extract position information from a data line and add it to the
   * {@link DataSet}'s {@link SensorValue}s.
   *
   * @param dataSet
   *          The dataset being processed.
   * @param file
   *          The current data file.
   * @param lineNumber
   *          The line number.
   * @param line
   *          The line contents.
   * @param coordinate
   *          The current {@link Coordinate}.
   */
  protected void extractPosition(DataSet dataSet, DataFile file, int lineNumber,
    List<String> line, Coordinate coordinate) {

    String longitude = null;
    String latitude = null;

    try {
      latitude = file.getLatitude(line);
      longitude = file.getLongitude(line);
    } catch (PositionException e) {
      dataSet.addProcessingMessage(getJobName(), file, lineNumber, e);
    }

    if (null != latitude && null != longitude) {
      sensorValues.create(FileDefinition.LONGITUDE_COLUMN_ID, coordinate,
        longitude);
      sensorValues.create(FileDefinition.LATITUDE_COLUMN_ID, coordinate,
        latitude);

      try {
        geoBounds.addLon(Double.parseDouble(longitude));
        geoBounds.addLat(Double.parseDouble(latitude));
      } catch (NumberFormatException e) {
        // Ignore it now. QC will pick it up later.
      }
    }
  }
}
