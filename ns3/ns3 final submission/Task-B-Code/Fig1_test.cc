/* -*- Mode:C++; c-file-style:"gnu"; indent-tabs-mode:nil; -*- */
/*
 * Copyright (c) 2018-20 NITK Surathkal
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 2 as
 * published by the Free Software Foundation;
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 *
 * Authors: Aarti Nandagiri <aarti.nandagiri@gmail.com>
 *          Vivek Jain <jain.vivek.anand@gmail.com>
 *          Mohit P. Tahiliani <tahiliani@nitk.edu.in>
 */

// This program simulates the following topology:
// 
// The link between R1 and R2 is a bottleneck link with 10 Mbps. All other
// links are 1000 Mbps.
//
// This program runs by default for 100 seconds and creates a new directory
// called 'bbr-results' in the ns-3 root directory. The program creates one
// sub-directory called 'pcap' in 'bbr-results' directory (if pcap generation
// is enabled) and three .dat files.
//
// (1) 'pcap' sub-directory contains six PCAP files:
//     * bbr-0-0.pcap for the interface on Sender
//     * bbr-1-0.pcap for the interface on Receiver
//     * bbr-2-0.pcap for the first interface on R1
//     * bbr-2-1.pcap for the second interface on R1
//     * bbr-3-0.pcap for the first interface on R2
//     * bbr-3-1.pcap for the second interface on R2
// (2) cwnd.dat file contains congestion window trace for the sender node
// (3) throughput.dat file contains sender side throughput trace
// (4) queueSize.dat file contains queue length trace from the bottleneck link
//
// BBR algorithm enters PROBE_RTT phase in every 10 seconds. The congestion
// window is fixed to 4 segments in this phase with a goal to achieve a better
// estimate of minimum RTT (because queue at the bottleneck link tends to drain
// when the congestion window is reduced to 4 segments).
//
// The congestion window and queue occupancy traces output by this program show
// periodic drops every 10 seconds when BBR algorithm is in PROBE_RTT phase.

#include "ns3/core-module.h"
#include "ns3/network-module.h"
#include "ns3/internet-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/applications-module.h"
#include "ns3/traffic-control-module.h"
#include "ns3/flow-monitor-module.h"
#include "ns3/csma-module.h"

using namespace ns3;


//=================================================================================
//
//            10 Gbps           200Mbps            10 Gbps
//  Sender3 -------------- R1 -------------- R2 -------------- Receiver3
//              5ms               25ms               5ms
//
//=================================================================================


uint64_t prev = 0;
Time prevTime = Seconds(0);

void StartFlow (Ptr<Socket>, Ipv4Address, uint16_t);
void WriteUntilBufferFull (Ptr<Socket>, uint32_t);

// Calculate throughput
static void
TraceThroughput (Ptr<FlowMonitor> monitor)
{
  FlowMonitor::FlowStatsContainer stats = monitor->GetFlowStats ();
  auto itr = stats.begin ();
  Time curTime = Now ();
  std::ofstream thr ("output/Fig1/throughput.txtt", std::ios::out | std::ios::app);
  thr <<  curTime.GetSeconds() << " " << 8 * (itr->second.txBytes - prev) / (1000 * 1000 * (curTime.GetSeconds () - prevTime.GetSeconds ())) << std::endl;
  prevTime = curTime;
  prev = itr->second.txBytes;
  Simulator::Schedule (Seconds (0.2), &TraceThroughput, monitor);
}

// Trace congestion window
static void CwndTracer (Ptr<OutputStreamWrapper> stream, uint32_t oldval, uint32_t newval)
{
  *stream->GetStream () << Simulator::Now ().GetSeconds () << " " << newval/1448.0 << std::endl;
}

void TraceCwnd (uint32_t nodeId, uint32_t socketId, uint32_t flow_id)
{
  AsciiTraceHelper ascii;
  Ptr<OutputStreamWrapper> stream = ascii.CreateFileStream ("output/Fig1/cwnd_dead" + std::to_string(flow_id) + ".txt");
  Config::ConnectWithoutContext ("/NodeList/" + std::to_string (nodeId) + "/$ns3::TcpL4Protocol/SocketList/" + std::to_string (socketId) + "/CongestionWindow", MakeBoundCallback (&CwndTracer, stream));
}





int main (int argc, char *argv [])
{
  // Naming the output directory using local system time
  
  std::string tcpTypeId = "TcpF2Custom";
  std::string queueDisc = "FifoQueueDisc";
  uint32_t delAckCount = 3;
  bool enablePcap = true;
  Time stopTime = Seconds (100);
  uint32_t flow = 3;

  CommandLine cmd (__FILE__);
  cmd.AddValue ("tcpTypeId", "Transport protocol to use: TcpNewReno, TcpBbr", tcpTypeId);
  cmd.AddValue ("delAckCount", "Delayed ACK count", delAckCount);
  cmd.AddValue ("enablePcap", "Enable/Disable pcap file generation", enablePcap);
  cmd.AddValue ("stopTime", "Stop time for applications / simulation time will be stopTime + 1", stopTime);
  cmd.Parse (argc, argv);

  queueDisc = std::string ("ns3::") + queueDisc;

  Config::SetDefault ("ns3::TcpL4Protocol::SocketType", StringValue ("ns3::" + tcpTypeId));
  Config::SetDefault ("ns3::TcpSocket::SndBufSize", UintegerValue (4194304));
  Config::SetDefault ("ns3::TcpSocket::RcvBufSize", UintegerValue (6291456));
  Config::SetDefault ("ns3::TcpSocket::InitialCwnd", UintegerValue (1));
  Config::SetDefault ("ns3::TcpSocket::DelAckCount", UintegerValue (delAckCount));
  Config::SetDefault ("ns3::TcpSocket::SegmentSize", UintegerValue (1448));
  Config::SetDefault ("ns3::DropTailQueue<Packet>::MaxSize", QueueSizeValue (QueueSize ("1p")));
  Config::SetDefault (queueDisc + "::MaxSize", QueueSizeValue (QueueSize ("100p")));

  NodeContainer sender, receiver;
  NodeContainer routers;
  sender.Create (3);
  receiver.Create (3);
  routers.Create (2);

  // Create the point-to-point link helpers
  PointToPointHelper bottleneckLink;
  bottleneckLink.SetDeviceAttribute  ("DataRate", StringValue ("200Mbps"));
  bottleneckLink.SetChannelAttribute ("Delay", StringValue ("25ms"));

  CsmaHelper csmaSender, csmaReceiver;
  csmaSender.SetChannelAttribute  ("DataRate", StringValue ("1Gbps"));
  csmaSender.SetChannelAttribute ("Delay", StringValue ("5ms"));
  csmaReceiver.SetChannelAttribute  ("DataRate", StringValue ("1Gbps"));
  csmaReceiver.SetChannelAttribute ("Delay", StringValue ("5ms"));

  // Create NetDevice containers
  NodeContainer tempSender, tempReceiver;
  tempSender.Add(routers.Get(0));
  for(uint32_t i=0; i<sender.GetN(); i++) tempSender.Add(sender.Get(i));

  tempReceiver.Add(routers.Get(1));
  for(uint32_t i=0; i<receiver.GetN(); i++) tempReceiver.Add(receiver.Get(i));

  NetDeviceContainer senderDevices = csmaSender.Install (tempSender);
  NetDeviceContainer r1r2 = bottleneckLink.Install (routers.Get (0), routers.Get (1));
  NetDeviceContainer receiverDevices = csmaReceiver.Install (tempReceiver);

  // Install Stack
  InternetStackHelper internet;
  internet.Install (sender);
  internet.Install (receiver);
  internet.Install (routers);

  // Assign IP addresses
  Ipv4AddressHelper ipv4;
  ipv4.SetBase ("10.0.0.0", "255.255.255.0");

  Ipv4InterfaceContainer i1i2 = ipv4.Assign (r1r2);

  ipv4.NewNetwork ();
  Ipv4InterfaceContainer is1 = ipv4.Assign (senderDevices);

  ipv4.NewNetwork ();
  Ipv4InterfaceContainer ir1 = ipv4.Assign (receiverDevices);

  // Populate routing tables
  Ipv4GlobalRoutingHelper::PopulateRoutingTables ();



  for(uint32_t i=1; i<=flow; i++){
    // Select sender side port
    uint16_t port = 50001;

    // // Install application on the sender
    BulkSendHelper source ("ns3::TcpSocketFactory", InetSocketAddress (ir1.GetAddress (i), port));
    if(i==1) source.SetAttribute ("MaxBytes", UintegerValue (0));
    else source.SetAttribute ("MaxBytes", UintegerValue (10));


    ApplicationContainer sourceApps = source.Install (sender.Get (i-1));
    uint32_t st = (i-1) * (stopTime.GetSeconds()/5);

    sourceApps.Start (Seconds ( st ));
    Simulator::Schedule (Seconds (st + 0.2), &TraceCwnd, sender.Get(i-1)->GetId(), 0, i);
    sourceApps.Stop (Seconds ( stopTime.GetSeconds() - st ));

    // Install application on the receiver
    PacketSinkHelper sink ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny (), port));
    ApplicationContainer sinkApps = sink.Install (receiver.Get (i-1));
    sinkApps.Start (Seconds (0.0));
    sinkApps.Stop (stopTime);





    // PacketSinkHelper sink ("ns3::TcpSocketFactory",
    //                      InetSocketAddress (Ipv4Address::GetAny (), port));

    // ApplicationContainer apps = sink.Install (receiver.Get (i-1));
    // apps.Start (Seconds (0.0));
    // apps.Stop (stopTime);

    // Ptr<Socket> localSocket =
    // Socket::CreateSocket (sender.Get (i-1), TcpSocketFactory::GetTypeId ());
    // localSocket->Bind ();
    // TraceCwnd(sender.Get(i-1)->GetId(), 0, i);


    // Simulator::ScheduleNow (&StartFlow, localSocket,
    //                       ir1.GetAddress (i), port);
  }

  

  // Generate PCAP traces if it is enabled
  if (enablePcap)
    {
      bottleneckLink.EnablePcapAll ("output/Fig1/bottleneck", false);
      csmaSender.EnablePcapAll ("output/Fig1/sender", false);
      csmaReceiver.EnablePcapAll ("output/Fig1/receiver", false);
    }

  // Check for dropped packets using Flow Monitor
  FlowMonitorHelper flowmon;
  Ptr<FlowMonitor> monitor = flowmon.InstallAll ();
  Simulator::Schedule (Seconds (0 + 0.000001), &TraceThroughput, monitor);

  Simulator::Stop (stopTime + TimeStep (1));
  Simulator::Run ();
  Simulator::Destroy ();

  return 0;
}





// //-----------------------------------------------------------------------------
// //-----------------------------------------------------------------------------
// //-----------------------------------------------------------------------------
// //begin implementation of sending "Application"
// void StartFlow (Ptr<Socket> localSocket,
//                 Ipv4Address servAddress,
//                 uint16_t servPort)
// {
//   NS_LOG_LOGIC ("Starting flow at time " <<  Simulator::Now ().GetSeconds ());
//   localSocket->Connect (InetSocketAddress (servAddress, servPort)); //connect

//   // tell the tcp implementation to call WriteUntilBufferFull again
//   // if we blocked and new tx buffer space becomes available
//   localSocket->SetSendCallback (MakeCallback (&WriteUntilBufferFull));
//   WriteUntilBufferFull (localSocket, localSocket->GetTxAvailable ());
// }

// void WriteUntilBufferFull (Ptr<Socket> localSocket, uint32_t txSpace)
// {
//   while (currentTxBytes < totalTxBytes && localSocket->GetTxAvailable () > 0) 
//     {
//       uint32_t left = totalTxBytes - currentTxBytes;
//       uint32_t dataOffset = currentTxBytes % writeSize;
//       uint32_t toWrite = writeSize - dataOffset;
//       toWrite = std::min (toWrite, left);
//       toWrite = std::min (toWrite, localSocket->GetTxAvailable ());
//       int amountSent = localSocket->Send (&data[dataOffset], toWrite, 0);
//       if(amountSent < 0)
//         {
//           // we will be called again when new tx space becomes available.
//           return;
//         }
//       currentTxBytes += amountSent;
//     }
//   if (currentTxBytes >= totalTxBytes)
//     {
//       localSocket->Close ();
//     }
// }