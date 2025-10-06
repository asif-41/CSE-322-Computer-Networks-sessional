import sys
import collections

cnt = len(sys.argv)
path = sys.argv[1]
fl = open(path, "r")
src_lines = fl.readlines()

time = float(sys.argv[2])



#   DATA LINES

data_lines = []
for line in src_lines:
    if "(DATA" in line:
        data_lines.append(line)
        


#   DATA RECEIVED LINES

rec = []
for line in data_lines:
    strings = line.split(" ")
    if strings[0] == "r": rec.append(line)


#   DATA TRANSMISSION LINES WITH PAYLOAD

payload_rec = []
for line in rec:
    if "Payload" in line: payload_rec.append(line)

# tar = open("wifi_payload", "w")
# for line in payload_rec: tar.writelines(line)



#   DETERMINING TOTAL TRANSMISSION IN BYTES

byte_sum = {}
for line in payload_rec:
    strings = line.split(" ")
    data = strings[2]
    data_split = data.split("/")  

    node = int(data_split[2])

    if node not in byte_sum:
        byte_sum[node] = 0

    idx = line.find("length")
    size = 0
    temp = "0123456789"

    for i in range(idx, len(line), 1):
        c = line[i]
        if c in temp:
            size = size*10 + int(c)
        elif size != 0: break

    byte_sum[node] += size


#   PRINTING THROUGHPUT

for key, value in byte_sum.items():
    print("node: " + str(key) + " throughput: " + str(value*8/time))

