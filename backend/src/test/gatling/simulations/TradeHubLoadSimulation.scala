package simulations

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import scala.concurrent.duration._

/**
 * TradeHub B2B Marketplace Load Testing Simulation
 * 
 * This simulation tests the platform under various load conditions:
 * - Normal Load: 100 concurrent users
 * - Peak Load: 1,000 concurrent users
 * - Stress Test: 5,000+ concurrent users (identify breaking point)
 * 
 * Key Endpoints Tested:
 * - Authentication (Login)
 * - Product Search & Listing
 * - RFQ Creation & Bidding
 * - File Uploads
 * - WebSocket Connections
 */
class TradeHubLoadSimulation extends Simulation {

  // ========== CONFIGURATION ==========
  val baseUrl = System.getProperty("baseUrl", "http://localhost:8080")
  val testDuration = System.getProperty("duration", "300").toInt.seconds
  
  val httpProtocol = http
    .baseUrl(baseUrl)
    .acceptHeader("application/json")
    .contentTypeHeader("application/json")
    .userAgentHeader("Gatling/TradeHub-LoadTest")

  // ========== TEST DATA FEEDERS ==========
  val userFeeder = csv("test-users.csv").random
  val productFeeder = csv("test-products.csv").random
  val searchTermFeeder = csv("search-terms.csv").random

  // ========== SCENARIO: USER AUTHENTICATION ==========
  val authScenario = scenario("User Authentication Flow")
    .feed(userFeeder)
    .exec(
      http("Login Request")
        .post("/api/auth/login")
        .body(StringBody("""{"email":"${email}","password":"${password}"}"""))
        .check(status.is(200))
        .check(jsonPath("$.token").saveAs("authToken"))
    )
    .pause(1, 3)

  // ========== SCENARIO: PRODUCT SEARCH ==========
  val searchScenario = scenario("Product Search & Browse")
    .feed(searchTermFeeder)
    .exec(
      http("Search Products")
        .get("/api/products/search")
        .queryParam("q", "${searchTerm}")
        .queryParam("page", "0")
        .queryParam("size", "20")
        .check(status.is(200))
        .check(responseTimeInMillis.lte(2000))
    )
    .pause(2, 5)
    .exec(
      http("Get Product Details")
        .get("/api/products/${productId}")
        .check(status.is(200))
    )
    .pause(1, 2)

  // ========== SCENARIO: RFQ CREATION ==========
  val rfqScenario = scenario("RFQ Creation & Bidding")
    .exec(authScenario)
    .exec(
      http("Create RFQ")
        .post("/api/rfqs")
        .header("Authorization", "Bearer ${authToken}")
        .body(StringBody(
          """{
            "title": "Bulk Order Request - Load Test",
            "description": "Test RFQ from load testing simulation",
            "productCategory": "Electronics",
            "quantity": 1000,
            "unit": "pieces",
            "targetPrice": 5000,
            "currency": "USD",
            "destinationCountry": "USA"
          }"""
        ))
        .check(status.is(200), status.is(201), status.is(429))
        .check(jsonPath("$.id").optional.saveAs("rfqId"))
    )
    .pause(3, 7)
    .doIf(session => session.contains("rfqId")) {
      exec(
        http("Submit Bid on RFQ")
          .post("/api/rfqs/${rfqId}/bids")
          .header("Authorization", "Bearer ${authToken}")
          .body(StringBody(
            """{
              "price": 4500,
              "currency": "USD",
              "deliveryDays": 14,
              "notes": "Competitive offer from load test"
            }"""
          ))
          .check(status.in(200, 201, 403, 429))
      )
    }

  // ========== SCENARIO: FILE UPLOAD ==========
  val fileUploadScenario = scenario("Document Upload Stress Test")
    .exec(authScenario)
    .exec(
      http("Upload Trade Document")
        .post("/api/documents/upload")
        .header("Authorization", "Bearer ${authToken}")
        .bodyPart(RawFileBodyPart("file", "test-document.pdf").contentType("application/pdf"))
        .asMultipartForm
        .check(status.in(200, 201, 429, 413))
    )
    .pause(5, 10)

  // ========== SCENARIO: WEBSOCKET CONNECTIONS ==========
  // Note: Gatling WebSocket support requires separate configuration
  val wsScenario = scenario("WebSocket Connection Test")
    .exec(authScenario)
    .exec(ws("Connect to WS")
      .connect("/ws")
      .onConnected(
        exec(ws("Subscribe to RFQ Updates")
          .sendText("""{"type":"SUBSCRIBE","destination":"/topic/rfq-updates"}""")
        )
      )
    )
    .pause(30.seconds)
    .exec(ws("Disconnect").close)

  // ========== LOAD PROFILES ==========
  
  // Normal Load: Baseline performance
  val normalLoad = Seq(
    authScenario.inject(rampUsers(100).during(60.seconds)),
    searchScenario.inject(rampUsers(500).during(120.seconds)),
    rfqScenario.inject(rampUsers(50).during(60.seconds))
  )

  // Peak Load: Expected maximum traffic
  val peakLoad = Seq(
    authScenario.inject(
      rampUsers(500).during(60.seconds),
      constantUsersPerSec(10).during(300.seconds)
    ),
    searchScenario.inject(
      rampUsers(2000).during(120.seconds),
      constantUsersPerSec(50).during(300.seconds)
    ),
    rfqScenario.inject(
      rampUsers(200).during(120.seconds),
      constantUsersPerSec(5).during(300.seconds)
    ),
    fileUploadScenario.inject(
      rampUsers(100).during(120.seconds)
    )
  )

  // Stress Test: Find breaking point
  val stressTest = Seq(
    authScenario.inject(
      stressPeakUsers(5000).during(600.seconds)
    ),
    searchScenario.inject(
      stressPeakUsers(10000).during(600.seconds)
    ),
    rfqScenario.inject(
      stressPeakUsers(2000).during(600.seconds)
    )
  )

  // Spike Test: Sudden traffic surge
  val spikeTest = Seq(
    searchScenario.inject(
      nothingFor(10.seconds),
      atOnceUsers(1000),
      nothingFor(30.seconds),
      atOnceUsers(5000),
      nothingFor(60.seconds)
    )
  )

  // ========== ASSERTIONS ==========
  setUp(
    // Choose which load profile to run via system property
    // mvn gatling:test -DloadProfile=normal
    System.getProperty("loadProfile", "normal") match {
      case "peak" => peakLoad
      case "stress" => stressTest
      case "spike" => spikeTest
      case _ => normalLoad
    }
  ).protocols(httpProtocol)
    .assertions(
      // Global assertions
      global.responseTime.percentile(95).lt(2000),  // p95 < 2s
      global.responseTime.percentile(99).lt(5000),  // p99 < 5s
      global.successfulRequests.percent.gt(95),      // >95% success rate
      global.failedRequests.percent.lt(5)            // <5% error rate
    )
}
