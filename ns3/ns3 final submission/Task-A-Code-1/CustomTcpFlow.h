#ifndef CUSTOM_TCP_FLOW_H
#define CUSTOM_TCP_FLOW_H

#include <map>

#include "ns3/application.h"
#include "ns3/core-module.h"
#include "ns3/network-module.h"

namespace ns3
{

    class CustomTcpFlow : public ns3::Application 
    {
        public:
            
            static TypeId GetTypeId (void);
            virtual TypeId GetInstanceTypeId (void) const;
        
            CustomTcpFlow ();
            virtual ~CustomTcpFlow();

            void Setup (uint32_t id, uint32_t srcId, uint32_t destId, uint32_t packetSize, uint32_t count, uint32_t countPerSec, 
                        Ptr<Socket> socket, Ptr<PacketSink> sinkApp, Address address);
            void ReceiveTrace(Ptr< const Packet > packet, const Address &address);

            void Print();

            uint32_t        m_flowId;
            uint32_t        m_srcId;
            uint32_t        m_destId;

            uint32_t        m_txBytes;
            uint32_t        m_rxBytes;
            uint32_t        m_inFlightBytes;
            uint32_t        m_lostBytes;
            uint32_t        m_txCount;
            uint32_t        m_rxCount;
            uint32_t        m_elapsedTime;
            uint32_t        m_maxRecTime;

        private:
            virtual void StartApplication (void);
            virtual void StopApplication (void);
            
            void ScheduleTx (void);
            void SendPacket (void);
        
            Ptr<Socket>     m_socket;
            Ptr<PacketSink> m_sinkApp;
            Address         m_peer;
            uint32_t        m_packetSize;
            uint32_t        m_nPackets;
            uint32_t        m_packetPerSec;
            EventId         m_sendEvent;
            bool            m_running;
    };
}

#endif




