// Copyright 2021 Howard Lau
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package riscv.core.fivestage_final

import chisel3._
import riscv.Parameters

class Control extends Module {
  val io = IO(new Bundle {
    val jump_flag = Input(Bool())
    val jump_instruction_id = Input(Bool())
    val rs1_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val rs2_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val memory_read_enable_ex = Input(Bool())
    val rd_ex = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val memory_read_enable_mem = Input(Bool())
    val rd_mem = Input(UInt(Parameters.PhysicalRegisterAddrWidth))

    val if2id_flush = Output(Bool())
    val id2ex_flush = Output(Bool())
    val pc_stall = Output(Bool())
    val if2id_stall = Output(Bool())
  })

  // Lab3(Final)
  io.if2id_flush := false.B
  io.id2ex_flush := false.B
  io.pc_stall := false.B
  io.if2id_stall := false.B
  val id_hitting_ex_while_jumping = (io.rd_ex =/= 0.U) && (io.rs1_id === io.rd_ex || io.rs2_id === io.rd_ex) && io.jump_instruction_id
  val id_hitting_mem_while_jumping = io.memory_read_enable_mem && (io.rd_mem =/= 0.U) && (io.rd_mem === io.rs1_id || io.rd_mem === io.rs2_id) && io.jump_instruction_id
  val hazardMem = io.memory_read_enable_ex && (io.rd_ex =/= 0.U) && (io.rd_ex === io.rs1_id || io.rd_ex === io.rs2_id)
  when(id_hitting_ex_while_jumping || hazardMem || id_hitting_mem_while_jumping){
    io.pc_stall := 1.B
    io.if2id_stall := 1.B
    io.id2ex_flush := 1.B
  }.elsewhen(io.jump_flag){
    io.if2id_flush := 1.B
  }
  //three kinds of adventure:
  //id needs ex while jumping? stall pc, stall if->id so the ins could repeat
  //flush id2ex so the "wrong" address wont be sent
  //id needs mem? the same
  //anything requiring EX,must wait
  //
  //after this,if there's a proper jumping inst
  // flush the if2id so that the next jumped inst in PC could get in
  // Lab3(Final) End
}
