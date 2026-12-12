grammar Config;

program : declaration* value EOF ;
declaration : LET name '=' value ;
name        : NAME | LET | MIN ;
value       : NUMBER      # Number
            | dictionary  # Object
            | name        # Reference
            | expression  # Computation
            ;
dictionary  : '{' (entry (',' entry)*)? '}' ;
entry       : name '=>' value ;
expression : '|' arithmetic value value '|' # BinaryExpression
           | '|' MIN value value value* '|'  # MinimumExpression
           ;
arithmetic : '+' | '-' | '*' ;

LET : 'let';
MIN : 'min';
NUMBER : [1-9] [0-9]* ;
NAME   : [a-zA-Z] [_a-zA-Z0-9]* ;
LINE_COMMENT  : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '(comment' ([ \t\r\n] .*?)? ')' -> skip ;
SPACE         : [ \t\r\n]+ -> skip ;
