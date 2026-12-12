grammar Config;

program : value EOF ;
name : NAME ;
value       : NUMBER      # Number
            | dictionary  # Object
            ;
dictionary  : '{' (entry (',' entry)*)? '}' ;
entry       : name '=>' value ;




NUMBER : [1-9] [0-9]* ;
NAME   : [a-zA-Z] [_a-zA-Z0-9]* ;
LINE_COMMENT  : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '(comment' ([ \t\r\n] .*?)? ')' -> skip ;
SPACE         : [ \t\r\n]+ -> skip ;
