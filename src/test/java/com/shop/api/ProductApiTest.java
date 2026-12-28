package com.shop.api;

import com.shop.app.DemoShop;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.io.IOException;
import org.testng.annotations.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ProductApiTest {
    private DemoShop shop;
    private int id;

    @BeforeClass
    public void start() throws IOException {
        shop = new DemoShop();
        RestAssured.baseURI = "http://127.0.0.1";
        RestAssured.port = shop.start(0);
        RestAssured.basePath = "/api/products";
    }

    @AfterClass(alwaysRun = true)
    public void stop() { shop.stop(); RestAssured.reset(); }

    @Test
    public void getAll() {
        given().when().get().then().statusCode(200).contentType(ContentType.JSON).time(lessThan(2000L)).body("size()", greaterThanOrEqualTo(4));
    }

    @Test
    public void create() {
        id = given().contentType(ContentType.JSON).body("{\"name\":\"Laptop Stand\",\"price\":899}")
                .when().post().then().statusCode(201).header("Location", notNullValue()).body("name", equalTo("Laptop Stand"))
                .extract().path("id");
    }

    @Test(dependsOnMethods = "create")
    public void replace() {
        given().contentType(ContentType.JSON).body("{\"name\":\"Stand Pro\",\"price\":999}")
                .when().put("/{id}", id).then().statusCode(200).body("price", equalTo(999));
    }

    @Test(dependsOnMethods = "replace")
    public void patch() {
        given().contentType(ContentType.JSON).body("{\"price\":949}")
                .when().patch("/{id}", id).then().statusCode(200).body("name", equalTo("Stand Pro"), "price", equalTo(949));
    }

    @Test(dependsOnMethods = "patch")
    public void delete() {
        given().when().delete("/{id}", id).then().statusCode(204);
        given().when().get("/{id}", id).then().statusCode(404).body("error", equalTo("Product not found"));
    }

    @DataProvider
    public Object[][] badBodies() { return new Object[][] {{"{\"price\":10}"}, {"{\"name\":\"Bad\",\"price\":-1}"}, {"not json"}}; }

    @Test(dataProvider = "badBodies")
    public void rejectsInvalidProduct(String body) {
        given().contentType(ContentType.JSON).body(body).when().post().then().statusCode(400).body("error", notNullValue());
    }
}
