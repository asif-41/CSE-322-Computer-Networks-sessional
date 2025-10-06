/* -*- Mode:C++; c-file-style:"gnu"; indent-tabs-mode:nil; -*- */
/*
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
 */

#include <fstream>
#include "ns3/core-module.h"
#include "ns3/network-module.h"
#include "ns3/internet-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/applications-module.h"
#include "CustomTcpFlow.h"



#define PURPLE_CODE "\033[95m"
#define CYAN_CODE "\033[96m"
#define TEAL_CODE "\033[36m"
#define BLUE_CODE "\033[94m"
#define GREEN_CODE "\033[32m"
#define YELLOW_CODE "\033[33m"
#define LIGHT_YELLOW_CODE "\033[93m"
#define RED_CODE "\033[91m"
#define BOLD_CODE "\033[1m"
#define END_CODE "\033[0m"



namespace ns3{

  NS_LOG_COMPONENT_DEFINE("CustomTcpFlow");
  NS_OBJECT_ENSURE_REGISTERED(CustomTcpFlow);

  TypeId CustomTcpFlow::GetTypeId()
  {
      static TypeId tid = TypeId("ns3::CustomTcpFlow")
                  .SetParent <Application> ()
                  .AddConstructor<CustomTcpFlow> ()
                  ;
      return tid;
  }

  TypeId CustomTcpFlow::GetInstanceTypeId() const
  {
      return CustomTcpFlow::GetTypeId();
  }



  CustomTcpFlow::CustomTcpFlow ()
    :  
      m_flowId (-1), 
      m_srcId(-1),
      m_destId(-1),
      m_txBytes (0), 
      m_rxBytes (0), 
      m_inFlightBytes (0),
      m_lostBytes (0),
      m_txCount (0), 
      m_rxCount (0), 
      m_elapsedTime (0), 
      m_maxRecTime (0),
      m_socket (0), 
      m_sinkApp (0),
      m_peer (), 
      m_packetSize (0), 
      m_nPackets (0), 
      m_packetPerSec (0),  
      m_sendEvent (), 
      m_running (false)
  {
  }

  CustomTcpFlow::~CustomTcpFlow()
  {
    m_socket = 0;
    m_sinkApp = 0;
  }

  void CustomTcpFlow::Print(){
    std::cout << "Inside custom tcp flow, id: " << m_flowId << ", " << m_srcId << " > " << m_destId << " at: " << Simulator::Now().GetSeconds() << std::endl;
    std::cout << "txBytes: " << m_txBytes << " rxBytes: " << m_rxBytes << " txCount: " << m_txCount << " rxCount: " << m_rxCount << std::endl;
    std::cout << "packetsPerSec: " << m_packetPerSec << " packetSize: " << m_packetSize << " count: " << m_nPackets << std::endl;
    std::cout << "BytesInFlight: " << m_inFlightBytes << " LostBytes: " << m_lostBytes << std::endl;
    std::cout << "App elapsed time: " << m_elapsedTime << " Receiving time: " << m_maxRecTime << "(ms)" << std::endl;
    std::cout << "eventId: " << m_sendEvent.GetUid() << " isRunning: " << m_running << std::endl;
    std::cout << std::endl;

    std::cout << "sink total receive: " << m_sinkApp->GetTotalRx() << std::endl;
    Ptr<TcpSocketBase> base = m_socket->GetObject<TcpSocketBase> ();
    std::cout << "socket buffer lost: " << base->GetTxBuffer()->GetLost() << std::endl;
    std::cout << "socket buffer inFlight: " << base->GetTxBuffer()->BytesInFlight() << std::endl;
    std::cout << "application elapsed time: " << m_elapsedTime << std::endl;
    std::cout << "communication elapsed time: " << m_maxRecTime << std::endl;
    std::cout << std::endl;
  }




  // void
  // MyApp::Setup (Ptr<Socket> socket, Address address, uint32_t packetSize, uint32_t nPackets, DataRate dataRate)

void 
CustomTcpFlow::Setup (uint32_t id, uint32_t srcId, uint32_t destId, uint32_t packetSize, uint32_t count, uint32_t countPerSec, 
        Ptr<Socket> socket, Ptr<PacketSink> sinkApp, Address address)
{
  m_flowId = id;
  m_socket = socket;
  m_peer = address;
  m_packetSize = packetSize;
  m_nPackets = count;
  m_packetPerSec = countPerSec;
  m_srcId = srcId;
  m_destId = destId;
  m_sinkApp = sinkApp;

  m_sinkApp->TraceConnectWithoutContext("Rx", MakeCallback(&CustomTcpFlow::ReceiveTrace, this));
}

  void
  CustomTcpFlow::StartApplication (void)
  {
    m_running = true;
    m_txBytes = 0;
    m_rxBytes = 0;
    m_txCount = 0;
    m_rxCount = 0;
    m_elapsedTime = 0;

    m_socket->Bind ();
    m_socket->Connect (m_peer);
    
    SendPacket ();
  }

  void 
  CustomTcpFlow::StopApplication (void)
  {
    m_running = false;
    m_elapsedTime = (m_stopTime - m_startTime).GetSeconds();
    if( (int) m_maxRecTime != 0) m_maxRecTime = (m_maxRecTime - m_startTime.GetMilliSeconds());

    Ptr<TcpSocketBase> base = m_socket->GetObject<TcpSocketBase> ();
    m_inFlightBytes = base->GetTxBuffer()->BytesInFlight();
    m_lostBytes = base->GetTxBuffer()->GetLost();

    if (m_sendEvent.IsRunning ())
      {
        Simulator::Cancel (m_sendEvent);
      }

    if (m_socket)
      {
        m_socket->Close ();
      }
  }


  void 
  CustomTcpFlow::SendPacket (void)
  {
    Ptr<Packet> packet = Create<Packet> (m_packetSize);
    NS_LOG_INFO("Sending packet " << m_srcId << " > " << m_destId << " count: " << m_txCount << " size: " << packet->GetSize() << " at time: " << Simulator::Now().GetMilliSeconds());
    
    m_socket->Send (packet);
    
    if(m_running){
      m_txBytes += packet->GetSize();
      m_txCount++;
    }

    if (m_txCount < m_nPackets)
      {
        ScheduleTx ();
      }
  }

  void 
  CustomTcpFlow::ScheduleTx (void)
  {
    if (m_running)
      {
        Time tNext (MilliSeconds (1000 / static_cast<double> (m_packetPerSec*8)));
        m_sendEvent = Simulator::Schedule (tNext, &CustomTcpFlow::SendPacket, this);
      }
  }

  void CustomTcpFlow::ReceiveTrace(Ptr< const Packet > packet, const Address &address){
    NS_LOG_INFO("Received a packet " << m_srcId << " > " << m_destId << " count: " << m_rxCount << " size: " << packet->GetSize() << " at time: " << Simulator::Now().GetMilliSeconds());
    if(m_running){
      m_maxRecTime = std::max(m_maxRecTime, (uint32_t) Simulator::Now().GetMilliSeconds());
      
      m_rxBytes += packet->GetSize();
      m_rxCount++;
    }
  }


}





