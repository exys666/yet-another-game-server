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
  