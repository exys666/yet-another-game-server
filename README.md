# Yet Another Game Server

This repository contains sample game server

## Requirements

### Endpoints

Service provides following endpoints:

- **getPlayer/{`playerId`}**
  
  Returns player state with `Levels`, `Leaderboard`, `News` and `Activity`
  
- **startBattle/{`playerId`}/levelId/{`levelId`}**
  
  Returns `battleId` and increment `Level` counter
  
- **completeBattle/{`playerId`}/battleId/{`battleId`}/score/{`score`}**
  
  Update players `score` and returns `Leaderboard` position

### Connected Systems

Service should utilize functionality provided by following services:

- `Leaderboard` Service
  
  - **getLeaderboardPosition/{`playerId`}**
    
    returns player's position
  
  - **getLeaderboard/{`startPosition`}/{`endPosition`}**
  
    returns list of leaderboard entries
  
  - **updateLeaderboardScore/{`playerId`}/score/{`score`}**
    
    increment player's score
  

- `PlayerProfile` Service

  - **gerPlayerDisplayName/{`playerId`}**
  
    returns player's display name


- `News` Service

  - **getNews/{`count`}**
  
    returns latest news


- `Config` Service

  - **getConfig**
    
    returns config JSON


## Design decisions and limitation

### Postgres as main storage

PostgreSQL provides atomic operations, reliable concurrency control, and transactional consistency, allowing app to enforce daily limits, increment counters, and create or update battle records within a single SQL statement. This keeps the implementation simple, avoids additional infrastructure and data synchronization between databases, and ensures PostgreSQL remains the single source of truth. 

#### Alternative - Redis

Redis could offer lower latency and higher throughput for certain operations. However, Redis introduces additional data consistency and persistence considerations because it primarily operates in memory. Although it supports persistence mechanisms, data durability depends on its configuration, and replication is generally asynchronous, which can result in recently written data being lost during certain failures.

### Player score synchronization

Since **updateLeaderboardScore/{`playerId`}/score/{`score`}** does not provide deduplication mechanism, application ignores score update failures.

#### Possible solutions:

##### Deduplication ID

**updateLeaderboardScore/{`playerId`}/score/{`score`}**  can be updated to support deduplication, `battelId` can be used as a potential deduplication key.
On application side this will require introducing `Transactional Outbox Pattern` to avoid rolling back transaction is case of request failure.

##### Full score synchronization

If this application is the one source of player's `score`, it can self keep track of `score` and handle update failures by checking current `score` state first. However, in such case it is questionable to have `leaderboard` as separate service.


## Possible architecture improvements

### Leaderboard player's names

Currently `Leaderboard` API does not provide player's name, this leads to quite tedious process to fetching it.
Since player always needs to see leaderboard with meaningful names, `Leaderboard` should handle it, making it easier for other services to fetch.

### Async score update

`Leaderboard` can potentially be updated asynchronously, using Queue or Event Streaming.

### Activity monitoring

Since entire solution contains multiple services, `Activity` monitoring should be part of Gateway to reflect activities from other services as well.
