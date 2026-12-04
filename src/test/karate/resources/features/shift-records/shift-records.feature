Feature: Worker-owned income shift records

  Background:
    * def auth = call read('classpath:support/access-token.feature') { username: 'worker-one' }
    * url baseUrl
    * def authHeader = 'Bearer ' + auth.token
    * configure headers = { Authorization: '#(authHeader)' }
    * def LocalDate = Java.type('java.time.LocalDate')
    * def offset = Math.floor(Math.random() * 36500)
    * def workDate = LocalDate.now().plusDays(offset).toString()
    * path 'api', 'v1', 'me', 'profile'
    * request { currency: 'USD', timeZone: 'UTC' }
    * method put
    * path 'api', 'v1', 'shifts'

  Scenario: Create, retrieve, list, update, and delete a shift
    Given request
      """
      {
        "workDate": "#(workDate)",
        "workedHours": 4.5,
        "distanceKm": 32.2,
        "platform": "Local Demo Platform",
        "baseEarnings": 90.00,
        "incentives": 10.00,
        "bonuses": 5.00
      }
      """
    When method post
    Then status 201
    And match response.grossEarnings == 105
    And match response.grossPerHour == 23.3333
    And match response.grossPerKm == 3.2609
    * def shiftId = response.id

    Given path 'api', 'v1', 'shifts', shiftId
    When method get
    Then status 200
    And match response.workedHours == 4.5

    Given path 'api', 'v1', 'shifts'
    And param from = workDate
    And param to = workDate
    When method get
    Then status 200
    And match response[*].id contains shiftId

    * path 'api', 'v1', 'me', 'profile'
    * request { currency: 'EUR', timeZone: 'UTC' }
    When method put
    Then status 409
    And match response.code == 'currency_locked'

    * def otherAuth = call read('classpath:support/access-token.feature') { username: 'worker-two' }
    * def otherHeader = 'Bearer ' + otherAuth.token
    * configure headers = { Authorization: '#(otherHeader)' }
    * path 'api', 'v1', 'me', 'profile'
    * request { currency: 'USD', timeZone: 'UTC' }
    * method put
    * path 'api', 'v1', 'shifts', shiftId
    When method get
    Then status 404
    * configure headers = { Authorization: '#(authHeader)' }

    Given path 'api', 'v1', 'shifts', shiftId
    And request
      """
      {
        "workDate": "#(workDate)",
        "workedHours": 5,
        "distanceKm": 34,
        "platform": "Local Demo Platform",
        "baseEarnings": 100,
        "incentives": 10,
        "bonuses": 0
      }
      """
    When method put
    Then status 200
    And match response.grossEarnings == 110

    Given path 'api', 'v1', 'income', 'summary'
    And param from = workDate
    And param to = workDate
    And param groupBy = 'DAY'
    When method get
    Then status 200
    And match response.periods[0].grossEarnings == 110

    Given path 'api', 'v1', 'shifts', shiftId
    When method delete
    Then status 204

    Given path 'api', 'v1', 'shifts', shiftId
    When method get
    Then status 404

    Given path 'api', 'v1', 'income', 'summary'
    And param from = workDate
    And param to = workDate
    And param groupBy = 'DAY'
    When method get
    Then status 200
    And match response.periods[0].grossEarnings == 0
    And match response.periods[0].grossPerHour == '#null'

  Scenario: Reject negative shift amounts
    Given request
      """
      {
        "workDate": "#(workDate)",
        "workedHours": 2,
        "baseEarnings": -1,
        "incentives": 0,
        "bonuses": 0
      }
      """
    When method post
    Then status 400
