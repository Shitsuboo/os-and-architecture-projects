addi        t1,         zero,       0
addi        t2,         zero,       3
addi        a0,         zero,       0x10000
    sw      a1,         512,        a0
    lw      a1,         512,        a0
    addi    a0,         a0,         512
    addi    t1,         t1,         1
    bne     t1,         t2,         -16
beq         s1,         s1,         24
mul         t2,         t2,         t2
slli        a1,         a1,         8
divu        s3,         t3,         s3
add         a1,         s3,         a1
sw          s1,         32,         a1
    addi    t1,         zero,       0
    addi    t2,         zero,       26
    sh      s7,         512,        a0
    addi    t1,         t1,         1
    bne     t1,         t2,         -8
jal         s2,         52
mulh        s7,         s8,         s9
sb          s1,         1,          t3
beq         t2,         t3,         0
bne         t1,         t4,         0
blt         s2,         s3,         0
bge         a2,         t0,         0
bltu        s5,         s6,         0
bgeu        t1,         t2,         0
lui         t4,         0x101
auipc       s1,         4
jal         t2,         8
andi        t1,         t2,         0xFF
jal         a3,         64
lh          s1,         2,          t2
lb          a0,         1,          t0
lbu         s2,         1,          t1
lhu         t1,         2,          t3
jalr        t4,         65660,      zero
ecall
ebreak
slli        s1,         s2,         2
srli        a0,         t0,         2
srai        s4,         s5,         2
sw          t1,         4,          t2
sh          t4,         2,          t5
sb          s1,         1,          t3
beq         t2,         t3,         0
bne         t1,         t4,         0
jal         a3,         64
auipc       s1,         4
jal         t2,         8
andi        t1,         t2,         0xFF
mulh        s7,         s8,         s9
lui         t4,         0b1011
slli        s1,         s2,         2
mulhu       t4,         t5,         a1
beq         t2,         t3,         0
addi        a0,         t0,         10
sw          t1,         4,          t2
sll         zero,       t0,         t1
sra         s4,         s5,         s6
xor         t4,         t5,         a0
ecall
bgeu        t1,         t2,         0
jal         a3,         64
rem         s4,         s5,         s6
jal         t2,         8
lbu         s2,         1,          t1
mul         s4,         s5,         s6
sh          t4,         2,          t5
slti        s4,         s5,         10
sra         s4,         s5,         s2
lhu         t1,         2,          t3
sw          t1,         4,          t2
lb          a0,         1,          t0
slt         a1,         t0,         t1
auipc       s1,         4
srli        a0,         t0,         2
srl         s1,         s2,         s3
xori        s1,         s2,         0xFF
jal         a3,         64
auipc       s2,         0x10
sh          sp,         0x20,       a1
slt         t4,         t4,         sp
div         a1,         s2,         s1
add         t1,         t2,         t3
sub         t4,         t5,         a1
sll         zero,       t0,         t1
srl         s1,         s2,         s3
sra         s4,         s5,         s6
and         s7,         s8,         s9
or          t1,         t2,         t3
xor         t4,         t5,         a0
slt         a1,         t0,         t1
sltu        s1,         s2,         s3
mul         s4,         s5,         s6
jal         a3,         64
