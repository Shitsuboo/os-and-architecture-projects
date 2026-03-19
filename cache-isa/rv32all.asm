add t1, t2, t3
sub t4, t5, a1
sll zero, t0, t1
srl s1, s2, s3
sra s4, s5, s6
and s7, s8, s9
or t1, t2, t3
xor t4, t5, a0
slt a1, t0, t1
sltu s1, s2, s3
mul s4, s5, s6
mulh s7, s8, s9
mulhsu t1, t2, t3
mulhu t4, t5, a1
div a0, t0, t1
divu s1, s2, s3
rem s4, s5, s6
remu s7, s8, s9
fence io, rw
andi t1, t2, 0xFF
ori t4, t5, 0xFF
xori s1, s2, 0xFF
addi a0, t0, 10
slti s4, s5, 10
sltiu t1, t2, 10
lw t4, 4, t5
lh s1, 2, t2
lb a0, 1, t0
lbu s2, 1, t1
lhu t1, 2, t3
jalr t4, 65660, zero
ecall
ebreak
slli s1, s2, 2
srli a0, t0, 2
srai s4, s5, 2
sw t1, 4, t2
sh t4, 2, t5
sb s1, 1, t3
beq t2, t3, 0
bne t1, t4, 0
blt s2, s3, 0
bge a2, t0, 0
bltu s5, s6, 0
bgeu t1, t2, 0
lui t4, 0x10000
auipc s1, 4
jal t2, 8
