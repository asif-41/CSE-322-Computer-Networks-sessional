set terminal png
set output "throughput-node.png"
set title "Throughput"
set xlabel "node"
set ylabel "throughput"
set yrange [0:]
plot "data-node.txt" using 1:2 with lines title "Throughput" lw 2

set terminal png
set output "EndDelay-node.png"
set title "End-End Delay"
set xlabel "node"
set ylabel "End-End Delay"
set yrange [0:]
plot "data-node.txt" using 1:3 with lines title "End-End delay" lw 2

set terminal png
set output "DeliveryRatio-node.png"
set title "Delivery Ratio Delay"
set xlabel "node"
set ylabel "Delivery Ratio"
set yrange [0:]
plot "data-node.txt" using 1:4 with lines title "Delivery Ratio" lw 2

set terminal png
set output "DropRatio-node.png"
set title "Drop Ratio Delay"
set xlabel "node"
set ylabel "Drop Ratio"
set yrange [0:]
plot "data-node.txt" using 1:5 with lines title "Drop Ratio" lw 2





set terminal png
set output "throughput-flow.png"
set title "Throughput"
set xlabel "flow"
set ylabel "throughput"
set yrange [0:]
plot "data-flow.txt" using 1:2 with lines title "Throughput" lw 2

set terminal png
set output "EndDelay-flow.png"
set title "End-End Delay"
set xlabel "flow"
set ylabel "End-End Delay"
set yrange [0:]
plot "data-flow.txt" using 1:3 with lines title "End-End delay" lw 2

set terminal png
set output "DeliveryRatio-flow.png"
set title "Delivery Ratio Delay"
set xlabel "flow"
set ylabel "Delivery Ratio"
set yrange [0:]
plot "data-flow.txt" using 1:4 with lines title "Delivery Ratio" lw 2

set terminal png
set output "DropRatio-flow.png"
set title "Drop Ratio Delay"
set xlabel "flow"
set ylabel "Drop Ratio"
set yrange [0:]
plot "data-flow.txt" using 1:5 with lines title "Drop Ratio" lw 2





set terminal png
set output "throughput-packet.png"
set title "Throughput"
set xlabel "packet"
set ylabel "throughput"
plot "data-packet.txt" using 1:2 with lines title "Throughput" lw 2

set terminal png
set output "EndDelay-packet.png"
set title "End-End Delay"
set xlabel "packet"
set ylabel "End-End Delay"
plot "data-packet.txt" using 1:3 with lines title "End-End delay" lw 2

set terminal png
set output "DeliveryRatio-packet.png"
set title "Delivery Ratio Delay"
set xlabel "packet"
set ylabel "Delivery Ratio"
plot "data-packet.txt" using 1:4 with lines title "Delivery Ratio" lw 2

set terminal png
set output "DropRatio-packet.png"
set title "Drop Ratio Delay"
set xlabel "packet"
set ylabel "Drop Ratio"
plot "data-packet.txt" using 1:5 with lines title "Drop Ratio" lw 2