Feature: Calendar income summaries

  Background:
    * def auth = call read('classpath:support/access-token.feature') { username: 'worker-one' }
    * url baseUrl
    * def authHeader = 'Bearer ' + auth.token
    * configure headers = { Authorization: '#(authHeader)' }
    * def LocalDate = Java.type('java.time.LocalDate')
    * def offset = Math.floor(Math.random() * 36500)
    * def date = LocalDate.now().plusDays(offset)
    * def workDate = date.toString()
    * def from = workDate
    * def to = workDate
    * path 'api', 'v1', 'me', 'profile'
    * request { currency: 'USD', timeZone: 'UTC' }
    * method put

  Scenario: Aggregate period income and rates, excluding unmeasured distance from per-kilometre rate
    Given path 'api', 'v1', 'shifts'
    And request
      """
      {
        "workDate": "#(workDate)",
        "workedHours": 2,
        "distanceKm": 20,
        "platform": "Summary Test",
        "baseEarnings": 100,
        "incentives": 10,
        "bonuses": 10
      }
      """
    When method post
    Then status 201
    * def measuredShiftId = response.id

    Given path 'api', 'v1', 'shifts'
    And request
      """
      {
        "workDate": "#(workDate)",
        "workedHours": 3,
        "platform": "Summary Test",
        "baseEarnings": 200,
        "incentives": 0,
        "bonuses": 0
      }
      """
    When method post
    Then status 201
    * def unmeasuredShiftId = response.id

    Given path 'api', 'v1', 'income', 'summary'
    And param from = from
    And param to = to
    And param groupBy = 'DAY'
    When method get
    Then status 200
    And match response.currency == 'USD'
    And match response.periods == '#[1]'
    And match response.periods[0].grossEarnings == 320
    And match response.periods[0].baseEarnings == 300
    And match response.periods[0].incentives == 10
    And match response.periods[0].bonuses == 10
    And match response.periods[0].workedHours == 5
    And match response.periods[0].distanceKm == 20
    And match response.periods[0].grossPerHour == 64
    And match response.periods[0].grossPerKm == 6

    Given path 'api', 'v1', 'shifts', measuredShiftId
    When method delete
    Then status 204
    Given path 'api', 'v1', 'shifts', unmeasuredShiftId
    When method delete
    Then status 204

  Scenario Outline: Return calendar buckets for <group>
    Given path 'api', 'v1', 'income', 'summary'
    And param from = from
    And param to = to
    And param groupBy = '<group>'
    When method get
    Then status 200
    And match response.grouping == '<group>'
    And match response.periods == '#[1]'
    And match response.periods[0].grossEarnings == 0
    And match response.periods[0].grossPerHour == '#null'
    And match response.periods[0].grossPerKm == '#null'

    Examples:
      | group  |
      | DAY    |
      | WEEK   |
      | MONTH  |
      | YEAR   |
