/*
Napiši Java konzolnu aplikaciju koja rješava sljedeći problem.

Kod unosa stavki (tablica Stavka) zabunom je unesena cijena po komadu za stavke sa id-evima 8 i 9.
Cijenu po komadu za stavku sa id-em 8 treba povećati za 10, a cijenu po komadu stavke sa id-em 9 treba smanjiti za 10
Osigurati da se obje izmjene dogode u transakciji, tj ili se izvrše obje izmjene ili niti jedna
Ispisati vrijednost stavki prije i nakon promjene
*/

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import javax.sql.DataSource;
import java.sql.*;

public class Zadatak_26_1_2026 {

    public static void main(String[] args) {

        DataSource dataSource = createDataSource();

        try (Connection connection = dataSource.getConnection()) {

            System.out.println("Uspješno spajanje na bazu!");

            System.out.println("Stavke prije promjene:");
            ispisiStavke(connection);

            connection.setAutoCommit(false);

            try (Statement stat1 = connection.createStatement();Statement stat2 = connection.createStatement()) {
                stat1.executeUpdate("UPDATE Stavka SET CijenaPoKomadu = CijenaPoKomadu + 10 WHERE IDStavka = 8");
                stat2.executeUpdate("UPDATE Stavka SET CijenaPoKomadu = CijenaPoKomadu - 10 WHERE IDStavka = 9");
                connection.commit();
                System.out.println("Transakcija uspješno izvršena!");

            } catch (SQLException e) {
                System.err.println("Transakcija poništena!");
                connection.rollback();
            }

            System.out.println("\nStavke nakon promjene:");
            ispisiStavke(connection);

        } catch (SQLException e) {
            System.err.println("Greška prilikom spajanja na bazu!");
            e.printStackTrace();
        }
    }

        public static void ispisiStavke(Connection connection) {
            String sql = "SELECT IDStavka, CijenaPoKomadu FROM Stavka WHERE IDStavka IN (8, 9)";
            try (Statement stmt = connection.createStatement();
                 ResultSet resultSet = stmt.executeQuery(sql)) {
                while (resultSet.next()) {
                    int id = resultSet.getInt("IDStavka");
                    double cijena = resultSet.getDouble("CijenaPoKomadu");

                    System.out.println("ID: " + id + " Cijena po komadu: " + cijena);
                }

            } catch (SQLException e) {
                System.err.println("Greška prilikom ispisa stavki!");
                e.printStackTrace();
            }
        }


        private static DataSource createDataSource() {
            SQLServerDataSource ds = new SQLServerDataSource();
            ds.setServerName("localhost");
            ds.setDatabaseName("AdventureWorksOBP");
            ds.setUser("sa");
            ds.setPassword("SQL");
            ds.setEncrypt(false);
            return ds;

        }
    }
