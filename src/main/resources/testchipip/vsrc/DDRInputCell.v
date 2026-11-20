module DDRInputCell #(
    parameter WIDTH = 1
) (
    input clock,
    input [WIDTH-1:0] d,
    output [WIDTH-1:0] q_rise,
    output [WIDTH-1:0] q_fall
);

    // REPLACE ME WITH A DDR INPUT CELL IF DESIRED

    reg [WIDTH-1:0] fall_data;
    always @(negedge clock) fall_data <= d;

    assign q_fall = fall_data;
    assign q_rise = d;

endmodule
