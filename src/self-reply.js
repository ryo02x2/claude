import { TwitterApi } from 'twitter-api-v2';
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

// キャッシュファイルパス
const CACHE_FILE = path.join(process.cwd(), 'coupon-cache.json');
const REPLY_CACHE_FILE = path.join(process.cwd(), 'reply-cache.json');

// セルフリプライ用のメッセージテンプレート
const REPLY_TEMPLATES = [
  // 追加情報
  {
    type: 'additional_info',
    messages: [
      '📊 プロップファームを選ぶポイント：\n\n✅ 資金提供額\n✅ チャレンジの難易度\n✅ 利益分配率\n✅ サポート体制\n\n詳しくはプロフィールのリンクをチェック！',
      '⚠️ プロップファーム利用時の注意点：\n\n・ルールを必ず確認\n・リスク管理を徹底\n・出金実績のある会社を選ぶ\n・クーポンで初期費用を節約！',
      '💡 豆知識：クーポンコードは期間限定のものが多いです。見つけたらすぐに利用するのがおすすめ！',
    ],
  },
  // プロモーション
  {
    type: 'promotion',
    messages: [
      '🔔 フォロー＆RT で最新クーポン情報をお届け！\n\nプロップファームのお得な情報を見逃さないでください👀',
      '📢 クーポン情報は随時更新中！\n\n気になるプロップファームがあればコメントで教えてください📝',
      '🎯 このアカウントでは、プロップファームの最新クーポン・割引情報を発信しています。\n\nぜひフォローして最新情報をゲット！',
    ],
  },
  // 質問喚起
  {
    type: 'engagement',
    messages: [
      '❓ みなさんはどのプロップファームを使っていますか？\n\nコメントで教えてください！参考になります🙏',
      '📊 今週一番人気だったプロップファームは？\n\n気になる方は「知りたい」とコメント！',
      '💬 プロップファームに関する質問があれば、お気軽にどうぞ！\n\n分かる範囲でお答えします📝',
    ],
  },
];

// キャッシュを読み込む
function loadCache(filePath) {
  try {
    if (fs.existsSync(filePath)) {
      return JSON.parse(fs.readFileSync(filePath, 'utf-8'));
    }
  } catch (error) {
    console.error('キャッシュ読み込みエラー:', error);
  }
  return {};
}

// キャッシュを保存する
function saveCache(filePath, cache) {
  try {
    fs.writeFileSync(filePath, JSON.stringify(cache, null, 2));
  } catch (error) {
    console.error('キャッシュ保存エラー:', error);
  }
}

// ランダムにメッセージを選択
function selectRandomReply(replyCache) {
  const usedMessages = replyCache.usedMessages || [];
  const allMessages = REPLY_TEMPLATES.flatMap(template =>
    template.messages.map((msg, idx) => ({
      type: template.type,
      message: msg,
      id: `${template.type}-${idx}`,
    }))
  );

  // 未使用のメッセージをフィルタリング
  let availableMessages = allMessages.filter(msg => !usedMessages.includes(msg.id));

  // すべて使用済みの場合はリセット
  if (availableMessages.length === 0) {
    replyCache.usedMessages = [];
    availableMessages = allMessages;
  }

  // ランダムに選択
  const selected = availableMessages[Math.floor(Math.random() * availableMessages.length)];
  return selected;
}

// 最新のツイートを取得
async function getLatestTweet() {
  try {
    // 自分のユーザー情報を取得
    const me = await rwClient.v2.me();
    const userId = me.data.id;

    // 自分の最新ツイートを取得
    const tweets = await rwClient.v2.userTimeline(userId, {
      max_results: 5,
      exclude: ['replies', 'retweets'],
      'tweet.fields': ['created_at', 'conversation_id'],
    });

    if (tweets.data && tweets.data.data && tweets.data.data.length > 0) {
      return tweets.data.data[0];
    }

    return null;
  } catch (error) {
    console.error('ツイート取得エラー:', error);
    return null;
  }
}

// セルフリプライを投稿
async function postSelfReply(tweetId, content) {
  try {
    const result = await rwClient.v2.reply(content, tweetId);
    console.log('セルフリプライ投稿成功:', result.data.id);
    return result.data;
  } catch (error) {
    console.error('セルフリプライ投稿エラー:', error);
    throw error;
  }
}

// メイン処理
async function main() {
  console.log('=== セルフリプライボット開始 ===');
  console.log(`実行時刻: ${new Date().toISOString()}`);

  // キャッシュを読み込む
  const couponCache = loadCache(CACHE_FILE);
  const replyCache = loadCache(REPLY_CACHE_FILE);

  // 最新のツイートを取得
  const latestTweet = await getLatestTweet();

  if (!latestTweet) {
    console.log('リプライ対象のツイートが見つかりません');
    return;
  }

  console.log(`対象ツイート: ${latestTweet.id}`);
  console.log(`作成日時: ${latestTweet.created_at}`);

  // 既にリプライ済みかチェック
  const repliedTweets = replyCache.repliedTweets || [];
  if (repliedTweets.includes(latestTweet.id)) {
    console.log('このツイートには既にリプライ済みです');

    // 次のリプライ時間をチェック
    const lastReplyTime = replyCache.lastReplyTime;
    if (lastReplyTime) {
      const timeSinceLastReply = Date.now() - new Date(lastReplyTime).getTime();
      const minutesSinceLastReply = Math.floor(timeSinceLastReply / 60000);
      console.log(`前回のリプライから${minutesSinceLastReply}分経過`);
    }

    return;
  }

  // リプライメッセージを選択
  const selectedReply = selectRandomReply(replyCache);
  console.log(`\n選択されたメッセージタイプ: ${selectedReply.type}`);
  console.log(`メッセージ内容:\n${selectedReply.message}`);

  // セルフリプライを投稿
  try {
    await postSelfReply(latestTweet.id, selectedReply.message);

    // キャッシュを更新
    replyCache.usedMessages = replyCache.usedMessages || [];
    replyCache.usedMessages.push(selectedReply.id);
    replyCache.repliedTweets = repliedTweets;
    replyCache.repliedTweets.push(latestTweet.id);
    replyCache.lastReplyTime = new Date().toISOString();

    // 古いエントリを削除
    if (replyCache.repliedTweets.length > 50) {
      replyCache.repliedTweets = replyCache.repliedTweets.slice(-25);
    }

    saveCache(REPLY_CACHE_FILE, replyCache);
    console.log('\nキャッシュを更新しました');
  } catch (error) {
    console.error('リプライ投稿に失敗しました:', error.message);
  }

  console.log('\n=== セルフリプライボット終了 ===');
}

main().catch(console.error);
