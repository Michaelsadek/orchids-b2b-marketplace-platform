'use client';

import { TrustScore, Badge } from '@/lib/api';
import { 
  ShieldCheckIcon, 
  StarIcon,
  CheckBadgeIcon,
  TrophyIcon,
  ChartBarIcon
} from '@heroicons/react/24/solid';

interface TrustScoreCardProps {
  trustScore: TrustScore;
  compact?: boolean;
}

export default function TrustScoreCard({ trustScore, compact = false }: TrustScoreCardProps) {
  const getScoreColor = (score: number) => {
    if (score >= 90) return 'text-green-600';
    if (score >= 75) return 'text-blue-600';
    if (score >= 50) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getScoreLevel = (score: number) => {
    if (score >= 90) return 'Excellent';
    if (score >= 75) return 'Good';
    if (score >= 50) return 'Average';
    if (score >= 25) return 'Below Average';
    return 'Poor';
  };

  const getScoreBgColor = (score: number) => {
    if (score >= 90) return 'bg-green-500';
    if (score >= 75) return 'bg-blue-500';
    if (score >= 50) return 'bg-yellow-500';
    return 'bg-red-500';
  };

  const getBadgeIcon = (badgeType: string) => {
    switch (badgeType) {
      case 'VERIFIED_EXPORTER':
      case 'VERIFIED_IMPORTER':
      case 'VERIFIED_SHIPPING':
        return <CheckBadgeIcon className="w-5 h-5 text-blue-500" />;
      case 'TOP_RATED_SUPPLIER':
        return <TrophyIcon className="w-5 h-5 text-yellow-500" />;
      case 'TRUSTED_PARTNER':
        return <ShieldCheckIcon className="w-5 h-5 text-green-500" />;
      default:
        return <StarIcon className="w-5 h-5 text-purple-500" />;
    }
  };

  if (compact) {
    return (
      <div className="flex items-center gap-3">
        <div className="relative">
          <div className={`w-12 h-12 rounded-full ${getScoreBgColor(trustScore.overallScore)} flex items-center justify-center`}>
            <span className="text-white font-bold text-sm">{Math.round(trustScore.overallScore)}</span>
          </div>
        </div>
        <div>
          <p className={`font-semibold ${getScoreColor(trustScore.overallScore)}`}>
            {getScoreLevel(trustScore.overallScore)}
          </p>
          <p className="text-xs text-gray-500">
            {trustScore.completedTransactions} transactions
          </p>
        </div>
        {trustScore.badges.length > 0 && (
          <div className="flex -space-x-1">
            {trustScore.badges.slice(0, 3).map((badge) => (
              <div key={badge.id} className="w-6 h-6 rounded-full bg-white shadow border flex items-center justify-center">
                {getBadgeIcon(badge.badgeType)}
              </div>
            ))}
          </div>
        )}
      </div>
    );
  }

  return (
    <div className="bg-white rounded-xl shadow-lg p-6">
      <div className="flex items-start justify-between mb-6">
        <div>
          <h3 className="text-lg font-semibold text-gray-900">{trustScore.companyName}</h3>
          <p className="text-sm text-gray-500">Trust Score</p>
        </div>
        <div className="text-right">
          <div className={`text-4xl font-bold ${getScoreColor(trustScore.overallScore)}`}>
            {Math.round(trustScore.overallScore)}
          </div>
          <p className={`text-sm font-medium ${getScoreColor(trustScore.overallScore)}`}>
            {getScoreLevel(trustScore.overallScore)}
          </p>
        </div>
      </div>

      {/* Score Breakdown */}
      <div className="space-y-3 mb-6">
        <ScoreBar label="Transactions" score={trustScore.transactionScore} />
        <ScoreBar label="Compliance" score={trustScore.complianceScore} />
        <ScoreBar label="Reviews" score={trustScore.reviewScore} />
        <ScoreBar label="Disputes" score={trustScore.disputeScore} />
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 gap-4 mb-6">
        <div className="bg-gray-50 rounded-lg p-3 text-center">
          <p className="text-2xl font-bold text-gray-900">{trustScore.completedTransactions}</p>
          <p className="text-xs text-gray-500">Completed</p>
        </div>
        <div className="bg-gray-50 rounded-lg p-3 text-center">
          <p className="text-2xl font-bold text-gray-900">{trustScore.totalTransactions}</p>
          <p className="text-xs text-gray-500">Total Transactions</p>
        </div>
      </div>

      {/* Badges */}
      {trustScore.badges.length > 0 && (
        <div>
          <h4 className="text-sm font-semibold text-gray-700 mb-3">Badges</h4>
          <div className="flex flex-wrap gap-2">
            {trustScore.badges.map((badge) => (
              <BadgeChip key={badge.id} badge={badge} />
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

function ScoreBar({ label, score }: { label: string; score: number }) {
  const getBarColor = (score: number) => {
    if (score >= 90) return 'bg-green-500';
    if (score >= 75) return 'bg-blue-500';
    if (score >= 50) return 'bg-yellow-500';
    return 'bg-red-500';
  };

  return (
    <div>
      <div className="flex justify-between text-sm mb-1">
        <span className="text-gray-600">{label}</span>
        <span className="font-medium">{Math.round(score)}%</span>
      </div>
      <div className="h-2 bg-gray-200 rounded-full overflow-hidden">
        <div 
          className={`h-full ${getBarColor(score)} transition-all duration-500`}
          style={{ width: `${score}%` }}
        />
      </div>
    </div>
  );
}

function BadgeChip({ badge }: { badge: Badge }) {
  const getBadgeColor = (type: string) => {
    if (type.includes('VERIFIED')) return 'bg-blue-100 text-blue-800';
    if (type.includes('TOP_RATED')) return 'bg-yellow-100 text-yellow-800';
    if (type.includes('TRUSTED')) return 'bg-green-100 text-green-800';
    return 'bg-purple-100 text-purple-800';
  };

  return (
    <span className={`inline-flex items-center gap-1 px-2 py-1 rounded-full text-xs font-medium ${getBadgeColor(badge.badgeType)}`}>
      {badge.badgeType.includes('VERIFIED') && <CheckBadgeIcon className="w-3 h-3" />}
      {badge.badgeType.includes('TOP_RATED') && <TrophyIcon className="w-3 h-3" />}
      {badge.badgeName}
    </span>
  );
}

export { BadgeChip, ScoreBar };
