/* -*- Mode:C++; c-file-style:"gnu"; indent-tabs-mode:nil; -*- */
/*
 * Copyright (c) 2014 Natale Patriciello <natale.patriciello@gmail.com>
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
 */

#include "tcp-f2.h"
#include "ns3/tcp-socket-state.h"

#include "ns3/log.h"

namespace ns3 {

NS_LOG_COMPONENT_DEFINE ("TcpF2Custom");
NS_OBJECT_ENSURE_REGISTERED (TcpF2Custom);

TypeId
TcpF2Custom::GetTypeId (void)
{
  static TypeId tid = TypeId ("ns3::TcpF2Custom")
    .SetParent<TcpCongestionOps> ()
    .AddConstructor<TcpF2Custom> ()
    .SetGroupName ("Internet")
  ;
  return tid;
}

TcpF2Custom::TcpF2Custom ()
  : TcpCongestionOps (),
  m_alpha (0.5),
  m_u (0.1),
  m_v (0.002),
  m_ss_frwrd (0.1),
  m_ss_bckOff (0.875),
  m_incScale_up_bound (4),
  m_incScale_low_bound (0.2),
  m_rtt_ref (MilliSeconds(50)),
  m_cWndCnt (0)
{
  NS_LOG_FUNCTION (this);
}

TcpF2Custom::TcpF2Custom (const TcpF2Custom &sock)
  : TcpCongestionOps (sock),
  m_alpha (sock.m_alpha),
  m_u (sock.m_u),
  m_v (sock.m_v),
  m_ss_frwrd (sock.m_ss_frwrd),
  m_ss_bckOff (sock.m_ss_bckOff),
  m_incScale_up_bound (sock.m_incScale_up_bound),
  m_incScale_low_bound (sock.m_incScale_low_bound),
  m_rtt_ref (sock.m_rtt_ref),
  m_cWndCnt (sock.m_cWndCnt)
{
  NS_LOG_FUNCTION (this);
}

TcpF2Custom::~TcpF2Custom ()
{
  NS_LOG_FUNCTION (this);
}

void
TcpF2Custom::RecalcParam (const Ptr<TcpSocketState> &tcb)
{
  NS_LOG_FUNCTION (this);
  NS_LOG_DEBUG ("Calculating nothing!");
}

void
TcpF2Custom::PktsAcked (Ptr<TcpSocketState> tcb, uint32_t segmentsAcked,
                     const Time &rtt)
{
  NS_LOG_FUNCTION (this << tcb << segmentsAcked << rtt);

  if (rtt == tcb->m_minRtt)
    {
      NS_LOG_DEBUG ("min rtt seen: " << rtt);
    }
}


uint32_t
TcpF2Custom::GetSsThresh (Ptr<const TcpSocketState> state,
                           uint32_t bytesInFlight)
{
  NS_LOG_FUNCTION (this << state << bytesInFlight);

  // In Linux, it is written as:  return max(tp->snd_cwnd >> 1U, 2U);
  return std::max<uint32_t> (2 * state->m_segmentSize, (uint32_t) ( ((double) state->m_cWnd ) * 0.875 ));
}


bool
TcpF2Custom::HasCongControl () const
{
  NS_LOG_FUNCTION (this);
  return true;
}

void
TcpF2Custom::CongControl (Ptr<TcpSocketState> tcb,
                     const TcpRateOps::TcpRateConnection &rc,
                     const TcpRateOps::TcpRateSample &rs)
{

    NS_LOG_FUNCTION (this << tcb);

    uint32_t w = tcb->m_cWnd / tcb->m_segmentSize;
    

    NS_LOG_DEBUG (tcb->TcpCongStateName << " " << rs.m_bytesLoss << " " << rs.m_priorInFlight << " " << rs.m_ackedSacked << " " << rc.m_rateDelivered);
    NS_LOG_DEBUG ("w in segments " << w << " m_cWndCnt " << m_cWndCnt);

    if(rs.m_bytesLoss <= 0) {
      // IncreaseWindow(tcb, rs.m_ackedSacked);
      return ;
    }

    if(w <= 32){
      double dec = w;
      dec = dec/2;

      NS_LOG_DEBUG ("Cutting half segment to m_cWndCnt");
      tcb->m_cWnd -= (uint32_t) (dec * tcb->m_segmentSize);
    }
    else if(w > 32 && w <= 256){
      double dec = w;
      dec = (dec-32)*0.09 + 16;

      tcb->m_cWnd -= (uint32_t) (dec * tcb->m_segmentSize);
    }
    else{
      double dec = w;
      dec = dec*0.1 + 0.002*std::pow(dec, 1.5);

      tcb->m_cWnd -= (uint32_t) (dec * tcb->m_segmentSize);
    }
    
    NS_LOG_DEBUG ("At end of CongestionControl(), m_cWnd: " << tcb->m_cWnd << " m_cWndCnt: " << m_cWndCnt);
}




void
TcpF2Custom::IncreaseWindow (Ptr<TcpSocketState> tcb, uint32_t segmentsAcked)
{
  NS_LOG_FUNCTION (this << tcb << segmentsAcked);

  // Linux tcp_in_slow_start() condition
  if (tcb->m_cWnd < tcb->m_ssThresh)
    {
      NS_LOG_DEBUG ("In slow start, m_cWnd " << tcb->m_cWnd << " m_ssThresh " << tcb->m_ssThresh);
      segmentsAcked = SlowStart (tcb, segmentsAcked);
    }
  else
    {
      NS_LOG_DEBUG ("In cong. avoidance, m_cWnd " << tcb->m_cWnd << " m_ssThresh " << tcb->m_ssThresh);
      CongestionAvoidance (tcb, segmentsAcked);
    }
}


uint32_t
TcpF2Custom::SlowStart (Ptr<TcpSocketState> tcb, uint32_t segmentsAcked)
{
  NS_LOG_FUNCTION (this << tcb << segmentsAcked);

  NS_ASSERT (tcb->m_cWnd <= tcb->m_ssThresh);

    if (segmentsAcked >= 1)
    {
      uint32_t sndCwnd = tcb->m_cWnd;
      double x = segmentsAcked * tcb->m_segmentSize; 
      x = x * 0.1;

      tcb->m_cWnd = std::min ((sndCwnd + (uint32_t) x ), (uint32_t)tcb->m_ssThresh);
      NS_LOG_INFO ("In SlowStart, updated to cwnd " << tcb->m_cWnd << " ssthresh " << tcb->m_ssThresh);
      return segmentsAcked - ((tcb->m_cWnd - sndCwnd) / tcb->m_segmentSize);
    }

  return 0;
}

void
TcpF2Custom::CongestionAvoidance (Ptr<TcpSocketState> tcb, uint32_t segmentsAcked)
{
  NS_LOG_FUNCTION (this << tcb << segmentsAcked);

    uint32_t w = tcb->m_cWnd / tcb->m_segmentSize;
    

    NS_LOG_DEBUG ("w in segments " << w << " m_cWndCnt " << m_cWndCnt << " segments acked " << segmentsAcked);

    // Floor w to 1 if w == 0 
    if (w == 0)
      {
        w = 1;
      }

    if(w <= 32){
      double incr = 1;
      double scale = tcb->m_minRtt.GetMilliSeconds();
      scale /= 50;

      if(scale > 4.0) scale = 4;
      else if(scale < 0.2) scale = 0.2;

      NS_LOG_DEBUG ("Adding 1 segment to m_cWndCnt");

      tcb->m_cWnd += (uint32_t) (incr * scale * tcb->m_segmentSize);
    }
    else{
      double incr = std::pow(w, 0.25) * 0.5;
      double scale = tcb->m_minRtt.GetMilliSeconds();
      scale /= 50;

      if(scale > 4.0) scale = 4;
      else if(scale < 0.2) scale = 0.2;

      tcb->m_cWnd += (uint32_t) (incr * scale * tcb->m_segmentSize);
    }
    
    NS_LOG_DEBUG ("At end of CongestionAvoidance(), m_cWnd: " << tcb->m_cWnd << " m_cWndCnt: " << m_cWndCnt);
}

Ptr<TcpCongestionOps>
TcpF2Custom::Fork (void)
{
  return CopyObject<TcpF2Custom> (this);
}

std::string
TcpF2Custom::GetName () const
{
  return "TcpF2Custom";
}


} // namespace ns3
