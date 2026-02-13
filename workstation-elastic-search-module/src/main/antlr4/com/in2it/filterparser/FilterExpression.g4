grammar FilterExpression;

expression
    : orExpression
    ;

orExpression
    : andExpression (OR andExpression)*
    ;

andExpression
    : notExpression (AND notExpression)*
    ;

notExpression
    : NOT? primaryExpression
    ;

primaryExpression
    : '(' expression ')'
    | standardCondition
    | inCondition
    | notInCondition
    | isNullCondition
    | isNotNullCondition
    | existsCondition
    | notExistsCondition
    ;

standardCondition
    : fieldPath operator value
    ;

inCondition
    : fieldPath IN '(' valueList ')'
    ;

notInCondition
    : fieldPath NOT IN '(' valueList ')'
    ;

isNullCondition
    : fieldPath IS NULL
    ;

isNotNullCondition
    : fieldPath IS NOT NULL
    ;

existsCondition
    : EXISTS fieldPath
    ;

notExistsCondition
    : NOT EXISTS fieldPath
    ;

fieldPath
    : IDENTIFIER ('.' IDENTIFIER)*
    ;

operator
    : '='
    | '!='
    | 'MATCHES'
    | 'CONTAINS'
    | '<'
    | '>'
    | '<='
    | '>='
    ;

valueList
    : value (',' value)*
    ;

value
    : STRING
    | NUMBER
    | IDENTIFIER
    ;

AND : 'AND';
OR  : 'OR';
NOT : 'NOT';
IN  : 'IN';
IS  : 'IS';
NULL : 'NULL';
EXISTS : 'EXISTS';

IDENTIFIER
    : [a-zA-Z_][a-zA-Z_0-9]*
    ;

NUMBER
    : [0-9]+
    ;

STRING
    : '\'' (~['\\] | '\\' .)* '\''
    ;

WS
    : [ \t\r\n]+ -> skip
    ;