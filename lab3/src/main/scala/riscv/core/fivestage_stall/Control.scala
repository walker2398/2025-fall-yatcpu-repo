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

package riscv.core.fivestage_stall

import chisel3._
import riscv.Parameters

class Control extends Module {
  val io = IO(new Bundle {
    val jump_flag = Input(Bool())
    val rs1_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val rs2_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val rd_ex = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val reg_write_enable_ex = Input(Bool())
    val rd_mem = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val reg_write_enable_mem = Input(Bool())

    val if2id_flush = Output(Bool())
    val id2ex_flush = Output(Bool())
    val pc_stall = Output(Bool())
    val if2id_stall = Output(Bool())
  })

  // Lab3(Stall)
  io.if2id_flush := false.B
  io.id2ex_flush := false.B

  io.pc_stall := false.B
  io.if2id_stall := false.B
  val hazardEx = io.reg_write_enable_ex && (io.rd_ex =/= 0.U) && (io.rd_ex === io.rs1_id || io.rd_ex === io.rs2_id)
  val hazardMem = io.reg_write_enable_mem && (io.rd_mem =/= 0.U) && (io.rd_mem === io.rs1_id || io.rd_mem === io.rs2_id)
  when(io.jump_flag){
    io.if2id_flush := 1.B
    io.id2ex_flush := 1.B
  }.elsewhen(hazardEx || hazardMem){
    io.pc_stall := 1.B
    io.if2id_stall := 1.B
    io.id2ex_flush := 1.B
  }
  // Jump taken in EX? Flush IF2ID and ID2EX. Both younger instructions are on the wrong path,
  // so any dependency detected in ID can be ignored on this cycle.
  // ID needs a register that EX or MEM will write? Hold PC and IF2ID to keep the consumer in ID.
  // Flush ID2EX to send a bubble into EX while the producer keeps moving toward WB.
  // Once the producer reaches WB, the register file gives ID the value being written that cycle.
  // Lab3(Stall) End
}
