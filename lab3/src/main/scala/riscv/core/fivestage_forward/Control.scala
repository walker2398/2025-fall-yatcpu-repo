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

package riscv.core.fivestage_forward

import chisel3._
import riscv.Parameters

class Control extends Module {
  val io = IO(new Bundle {
    val jump_flag = Input(Bool())
    val rs1_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val rs2_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val memory_read_enable_ex = Input(Bool())
    val rd_ex = Input(UInt(Parameters.PhysicalRegisterAddrWidth))

    val if2id_flush = Output(Bool())
    val id2ex_flush = Output(Bool())
    val pc_stall = Output(Bool())
    val if2id_stall = Output(Bool())
  })

  // Lab3(Forward)
  io.if2id_flush := false.B
  io.id2ex_flush := false.B
  io.pc_stall := false.B
  io.if2id_stall := false.B

  val hazardMem = io.memory_read_enable_ex && (io.rd_ex =/= 0.U) && (io.rd_ex === io.rs1_id || io.rd_ex === io.rs2_id)
  when(io.jump_flag){
    io.if2id_flush := 1.B
    io.id2ex_flush := 1.B
  }.elsewhen(hazardMem){
    io.pc_stall := 1.B
    io.if2id_stall := 1.B
    io.id2ex_flush := 1.B
  }
  // Jump taken in EX? Flush IF2ID and ID2EX. The instructions in IF and ID are on the wrong path.
  // ID needs the ALU result now being computed in EX? Next cycle MEM can forward it to EX.
  // ID needs the result of a load in EX? EX has only the address. Hold PC and IF2ID for one cycle
  // and flush ID2EX. The load goes through MEM while the bubble is in EX.
  // When the consumer reaches EX one cycle later, WB can forward the loaded value.
  // Lab3(Forward) End
}
