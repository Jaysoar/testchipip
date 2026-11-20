package testchipip.serdes

import chisel3._
import chisel3.util._
import testchipip.clocking.{DDROutputCell, DDRInputCell}

// DDR pin adapters: each cycle carries one 2w-bit phit over w pins, low half after the
// rising edge, high half after the falling edge. valid/ready stay single data rate.

class DDRPhitTx(w: Int) extends Module {
  override def desiredName = s"DDRPhitTx_w${w}"
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(new Phit(2 * w)))
    val out = Decoupled(new Phit(w))
  })

  val full = RegInit(false.B)
  io.in.ready := !full || io.out.ready
  when (io.in.ready) { full := io.in.valid }

  val cell = Module(new DDROutputCell(w))
  cell.io.clock := clock
  cell.io.reset := reset.asBool
  cell.io.en := io.in.fire
  cell.io.d_rise := io.in.bits.phit(w - 1, 0)
  cell.io.d_fall := io.in.bits.phit(2 * w - 1, w)

  io.out.valid := full
  io.out.bits.phit := cell.io.q
}

class DDRPhitRx(w: Int) extends Module {
  override def desiredName = s"DDRPhitRx_w${w}"
  val io = IO(new Bundle {
    val in = Flipped(Decoupled(new Phit(w)))
    val out = Decoupled(new Phit(2 * w))
  })

  val cell = Module(new DDRInputCell(w))
  cell.io.clock := clock
  cell.io.d := io.in.bits.phit

  io.out.valid := io.in.valid
  io.out.bits.phit := Cat(cell.io.q_rise, cell.io.q_fall)
  io.in.ready := io.out.ready
}
