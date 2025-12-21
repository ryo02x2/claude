import { TwitterApi } from 'twitter-api-v2';
import fetch from 'node-fetch';
import * as cheerio from 'cheerio';
import fs from 'fs';
import path from 'path';

// X (Twitter) API クライアントの初期化
const twitterClient = new TwitterApi({
  appKey: process.env.TWITTER_API_KEY,
  appSecret: process.env.TWITTER_API_SECRET,
  accessToken: process.env.TWITTER_ACCESS_TOKEN,
  accessSecret: process.env.TWITTER_ACCESS_SECRET,
});

const rwClient = twitterClient.readWrite;

// プロップファームのクーポン情報源（例）
const PROP_FIRMS = [
  {
    name: 'FTMO',
    url: 'https://ftmo.com/',
    affiliate: 'https://ftmo.com/en/?affiliates=propfirmcoupon',
  },
  {
    name: 'The Funded Trader',
    url: 'https://thefundedtraderprogram.com/',
    affiliate: 'https://thefundedtraderprogram.com/?ref=propfirmcoupon',
  },
  {
    name: 'Fintokei',
    url: 'https://www.fintokei.com/',
    affiliate: 'https://www.fintokei.com/?ref=propfirmcoupon',
  },
  {
    name: 'MyForexFunds',
    url: 'https://myforexfunds.com/',
    affiliate: 'https://myforexfunds.com/?ref=propfirmcoupon',
  },
  {
    name: 'Funding Pips',
    url: 'https://fundingpips.com/',
    affiliate: 'https://fundingpips.com/?ref=propfirmcoupon',
  },
];

// クーポン情報を保存するファイルパス
const CACHE_FILE = path.join(process.cwd(), 'coupon-cache.json');

// キャッシュを読み込む
function loadCache() {
  try {
    if (fs.existsSync(CACHE_FILE)) {
      return JSON.parse(fs.readFileSync(CACHE_FILE, 'utf-8'));
    }
  } catch (error) {
    console.error('キャッシュ読み込みエラー:', error);
  }
  return { postedCoupons: [], lastTweetId: null };
}

// キャッシュを保存する
function saveCache(cache) {
  try {
    fs.writeFileSync(CACHE_FILE, JSON.stringify(cache, null, 2));
  } catch (error) {
    console.error('キャッシュ保存エラー:', error);
  }
}

// クーポン情報を取得（実際のスクレイピングロジックを実装）
async function fetchCouponInfo(firm) {
  try {
    const response = await fetch(firm.url, {
      headers: {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
      },
    });

    if (!response.ok) {
      console.log(`${firm.name}: ページ取得失敗 (${response.status})`);
      return null;
    }

    const html = await response.text();
    const $ = cheerio.load(html);

    // クーポンコードやプロモーション情報を探す
    const couponPatterns = [
      /coupon[:\s]*([A-Z0-9]+)/gi,
      /code[:\s]*([A-Z0-9]+)/gi,
      /discount[:\s]*(\d+%)/gi,
      /([A-Z0-9]{5,15}OFF)/gi,
      /promo[:\s]*([A-Z0-9]+)/gi,
    ];

    const coupons = [];
    const textContent = $('body').text();

    for (const pattern of couponPatterns) {
      const matches = textContent.matchAll(pattern);
      for (const match of matches) {
        if (match[1] && match[1].length >= 3 && match[1].length <= 20) {
          coupons.push(match[1].toUpperCase());
        }
      }
    }

    // バナーやセール情報をチェック
    const saleInfo = [];
    $('[class*="sale"], [class*="promo"], [class*="discount"], [class*="banner"]').each((_, el) => {
      const text = $(el).text().trim();
      if (text && text.length < 100) {
        saleInfo.push(text);
      }
    });

    return {
      firm: firm.name,
      coupons: [...new Set(coupons)],
      saleInfo: saleInfo.slice(0, 3),
      affiliate: firm.affiliate,
    };
  } catch (error) {
    console.error(`${firm.name} スクレイピングエラー:`, error.message);
    return null;
  }
}

// ツイート本文を生成
function generateTweetContent(couponData) {
  const { firm, coupons, saleInfo, affiliate } = couponData;

  let tweet = `🎫 【${firm}】クーポン情報更新\n\n`;

  if (coupons.length > 0) {
    tweet += `💰 クーポンコード:\n`;
    coupons.slice(0, 3).forEach(code => {
      tweet += `  📌 ${code}\n`;
    });
  }

  if (saleInfo.length > 0) {
    tweet += `\n🔥 セール情報:\n`;
    saleInfo.slice(0, 2).forEach(info => {
      const truncated = info.substring(0, 50);
      tweet += `  • ${truncated}${info.length > 50 ? '...' : ''}\n`;
    });
  }

  tweet += `\n🔗 詳細はこちら:\n${affiliate}\n`;
  tweet += `\n#プロップファーム #${firm.replace(/\s+/g, '')} #FX #トレード #クーポン`;

  // ツイートの文字数制限を考慮
  if (tweet.length > 280) {
    tweet = tweet.substring(0, 277) + '...';
  }

  return tweet;
}

// Xにツイートを投稿
async function postTweet(content) {
  try {
    const result = await rwClient.v2.tweet(content);
    console.log('ツイート投稿成功:', result.data.id);
    return result.data;
  } catch (error) {
    console.error('ツイート投稿エラー:', error);
    throw error;
  }
}

// メイン処理
async function main() {
  console.log('=== クーポン監視ボット開始 ===');
  console.log(`実行時刻: ${new Date().toISOString()}`);

  const cache = loadCache();
  const newCoupons = [];

  for (const firm of PROP_FIRMS) {
    console.log(`\n${firm.name} をチェック中...`);

    const couponData = await fetchCouponInfo(firm);

    if (couponData && (couponData.coupons.length > 0 || couponData.saleInfo.length > 0)) {
      // 新しいクーポンかどうかをチェック
      const cacheKey = `${firm.name}-${couponData.coupons.join('-')}`;

      if (!cache.postedCoupons.includes(cacheKey)) {
        newCoupons.push(couponData);
        cache.postedCoupons.push(cacheKey);
      } else {
        console.log(`${firm.name}: 既存のクーポン情報（スキップ）`);
      }
    }

    // レート制限を避けるため少し待機
    await new Promise(resolve => setTimeout(resolve, 2000));
  }

  // 新しいクーポンがあればツイート
  if (newCoupons.length > 0) {
    console.log(`\n${newCoupons.length}件の新しいクーポン情報を投稿します`);

    for (const couponData of newCoupons) {
      try {
        const tweetContent = generateTweetContent(couponData);
        console.log('\n投稿内容:');
        console.log(tweetContent);

        const result = await postTweet(tweetContent);
        cache.lastTweetId = result.id;

        // 連続投稿を避けるため待機
        await new Promise(resolve => setTimeout(resolve, 5000));
      } catch (error) {
        console.error('投稿失敗:', error.message);
      }
    }
  } else {
    console.log('\n新しいクーポン情報はありません');
  }

  // キャッシュを更新（古いエントリを削除）
  if (cache.postedCoupons.length > 100) {
    cache.postedCoupons = cache.postedCoupons.slice(-50);
  }
  saveCache(cache);

  console.log('\n=== クーポン監視ボット終了 ===');
}

main().catch(console.error);
