Feature: Protected income API

  Scenario: Reject requests without an access token
    Given url baseUrl
    And path 'api', 'v1', 'me', 'profile'
    When method get
    Then status 401
