package ro.curs.qa.jenkins;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class RegisterTest {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://apps.qualiadept.eu/hapifyme/";
    }

    @Test(description = "Register cu date valide - asteptam 200 sau 201")
    public void testRegisterSuccess() {
        // Folosim timestamp pentru a genera un username unic la fiecare rulare
        String uniqueUser = "qa_user_" + System.currentTimeMillis();
        String payload = "{ \"username\": \"" + uniqueUser + "\", \"password\": \"Pass1234!\", \"email\": \"" + uniqueUser + "@test.com\" }";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/login_register.php")
                .then()
                .extract().response();

        System.out.println("Username generat: " + uniqueUser);
        System.out.println("Status code: " + response.getStatusCode());
        System.out.println("Response body: " + response.getBody().asString());

        Assert.assertTrue(
                response.getStatusCode() == 200 || response.getStatusCode() == 201,
                "Register valid ar trebui sa returneze 200 sau 201! Primit: " + response.getStatusCode()
        );
    }

    @Test(description = "Register cu email invalid - asteptam eroare")
    public void testRegisterInvalidEmail() {
        String payload = "{ \"username\": \"user_test\", \"password\": \"Pass1234!\", \"email\": \"nu-e-email\" }";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/login_register.php")
                .then()
                .extract().response();

        System.out.println("Status code: " + response.getStatusCode());

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Register cu email invalid NU ar trebui sa fie acceptat!");
    }

    @Test(description = "Register fara parola - asteptam eroare")
    public void testRegisterMissingPassword() {
        String payload = "{ \"username\": \"user_test\", \"password\": \"\", \"email\": \"test@test.com\" }";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/login_register.php")
                .then()
                .extract().response();

        System.out.println("Status code: " + response.getStatusCode());

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Register fara parola NU ar trebui sa fie permis!");
    }
}