import sys
import collections

cnt = len(sys.argv)
lines = []

for i in range(1, cnt, 1):
    file = open(sys.argv[i])
    temp = file.readlines()

    for line in temp: lines.append(line)

dict = {}
for line in lines:
    strings = line.split(" ")
    time = strings[1]

    if time in dict:
        dict[time].append(line)
    else: 
        bleh = []
        bleh.append(line)
        dict[time] = bleh


od = collections.OrderedDict(sorted(dict.items()))

merged_lines = []
for k,v in od.items():
    for item in v:
        merged_lines.append(item)


tar = open("Merged.tr", "w")
for line in merged_lines: tar.writelines(line)

str = "Payload (size=1000)"
payload_lines = [] 

for line in merged_lines:
    if str in line: payload_lines.append(line)

tar2 = open("payload", "w")
for line in payload_lines: tar2.writelines(line)
