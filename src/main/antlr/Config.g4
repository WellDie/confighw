grammar Config;

program : declaration* value EOF ;
declaration : LET name '=' value ;
name        : NAME | LET ;
value       : NUMBER      # Number
            | dictionary  # Object
            | name        # Reference
            ;
dictionary  : '{' (entry (',' entry)*)? '}' ;
entry       : name '=>' value ;


LET : 'let';

NUMBER : [1-9] [0-9]* ;
NAME   : [a-zA-Z] [_a-zA-Z0-9]* ;
LINE_COMMENT  : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '(comment' ([ \t\r\n] .*?)? ')' -> skip ;
SPACE         : [ \t\r\n]+ -> skip ;
