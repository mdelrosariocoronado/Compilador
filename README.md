# COMPILADOR
## Estructura POSIBLE a implementar a futuro

compilador/

├── docs/

│   ├── informe.md             

│   └── catalogo_acciones.md

├── src/

│   ├── lexer/

│   │   ├── Lexer.java         

│   │   ├── TransitionMatrix.java 

│   │   ├── SemanticAction.java

│   │   └── CharacterClassifier.java

│   ├── symbols/

│   │   └── SymbolTable.java   

│   └── model/
│       ├── Token.java
│       └── ErrorLexico.java
└── tests/
    └── casos_prueba.txt      
