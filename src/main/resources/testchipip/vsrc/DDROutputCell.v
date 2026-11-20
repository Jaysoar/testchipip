module DDROutputCell #(
    parameter WIDTH = 1
) (
    input clock,
    input reset,
    input en,
    input [WIDTH-1:0] d_rise,
    input [WIDTH-1:0] d_fall,
    output [WIDTH-1:0] q
);

    // REPLACE ME WITH A DDR OUTPUT CELL IF DESIRED

    reg [WIDTH-1:0] rise_data;
    reg [WIDTH-1:0] fall_data;
    always @(posedge clock)
        if (en) begin
            rise_data <= d_rise;
            fall_data <= d_fall;
        end

    // Phase from flops (not the raw clock) so q never races the clock edge in sim
    reg rise_phase;
    reg fall_phase;
    always @(posedge clock) rise_phase <= reset ? 1'b0 : fall_phase;
    always @(negedge clock) fall_phase <= reset ? 1'b0 : !rise_phase;
    wire second_half = rise_phase != fall_phase;

    assign q = second_half ? fall_data : rise_data;

endmodule
