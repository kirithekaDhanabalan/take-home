Feature: Worker profile

  Background:
    * def auth = call read('classpath:support/access-token.feature') { username: 'worker-two' }
    * url baseUrl
    * def authHeader = 'Bearer ' + auth.token
    * configure headers = { Authorization: '#(authHeader)' }
    * path 'api', 'v1', 'me', 'profile'

  Scenario: Create and retrieve a profile with a currency and time zone
    Given request { currency: 'USD', timeZone: 'America/New_York' }
    When method put
    Then status 200
    And match response == { currency: 'USD', timeZone: 'America/New_York' }

    Given path 'api', 'v1', 'me', 'profile'
    When method get
    Then status 200
    And match response.currency == 'USD'

  Scenario: Reject an invalid time zone
    Given request { currency: 'USD', timeZone: 'not-a-zone' }
    When method put
    Then status 400
    And match response.code == 'invalid_request'
