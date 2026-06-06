package ro.curs.qa.jenkins;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class LoginTest {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://apps.qualiadept.eu/hapifyme/";
    }

    @Test(description = "Login cu credentiale valide - asteptam 200")
    public void testLoginSuccess() {
        String payload = "{ \"username\": \"student_qa\", \"password\": \"securePass123\" }";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/login_register.php")
                .then()
                .extract().response();

        System.out.println("Status code: " + response.getStatusCode());
        System.out.println("Response body: " + response.getBody().asString());

        Assert.assertEquals(response.getStatusCode(), 200,
                "Login valid ar trebui sa returneze 200!");
    }

    @Test(description = "Login cu parola gresita - asteptam 401")
    public void testLoginWrongPassword() {
        String payload = "{ \"username\": \"student_qa\", \"password\": \"parolaGresita\" }";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/login_register.php")
                .then()
                .extract().response();

        System.out.println("Status code: " + response.getStatusCode());

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Login cu parola gresita NU ar trebui sa returneze 200!");
    }

    @Test(description = "Login fara username - asteptam eroare")
    public void testLoginMissingUsername() {
        String payload = "{ \"username\": \"\", \"password\": \"securePass123\" }";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/login_register.php")
                .then()
                .extract().response();

        System.out.println("Status code: " + response.getStatusCode());

        Assert.assertNotEquals(response.getStatusCode(), 200,
                "Login fara username NU ar trebui sa fie permis!");
    }
}