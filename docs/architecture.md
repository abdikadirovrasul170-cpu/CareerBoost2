# CareerBoost Architecture

Layered architecture:
- controller: REST endpoints
- service: business logic
- repository: database access
- model: JPA entities
- dto: API request/response objects
- security: JWT authentication
- patterns: Strategy, Factory, Observer

Main entity: Resume. Each resume belongs to one AppUser.
Roles: CANDIDATE and EMPLOYER.
