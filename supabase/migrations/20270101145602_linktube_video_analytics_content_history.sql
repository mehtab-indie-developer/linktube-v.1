create or replace function public.get_my_linktube_video_analytics()
returns table (analytics jsonb)
language plpgsql
stable
security definer
set search_path = ''
as $function$
declare
    v_creator_id uuid := (select auth.uid());
    v_today_utc date := (now() at time zone 'UTC')::date;
begin
    if v_creator_id is null then
        raise exception 'Sign in to view creator analytics.' using errcode = '42501';
    end if;

    return query
    with owned_content as (
        select
            content.id,
            content.title,
            content.content_type,
            content.category,
            content.created_at,
            coalesce((
                select pg_catalog.sum(engagement.view_count)::bigint
                from public.creator_content_engagement as engagement
                where engagement.content_id = content.id
            ), 0::bigint) as total_views,
            coalesce((
                select pg_catalog.count(*)::bigint
                from public.creator_content_engagement as engagement
                where engagement.content_id = content.id
                  and engagement.is_liked
            ), 0::bigint) as total_likes,
            coalesce((
                select pg_catalog.count(*)::bigint
                from public.user_download_history as downloads
                where downloads.content_id = content.id::text
                  and downloads.download_type = 'video'
                  and downloads.status = 'completed'
            ), 0::bigint) as completed_downloads
        from public.creator_content as content
        where content.creator_id = v_creator_id
          and content.visibility = 'public'
          and content.content_type in ('video', 'shot', 'short')
    ),
    daily_series as (
        select
            days.report_date,
            coalesce(views.view_count, 0)::bigint as view_count
        from pg_catalog.generate_series(
            (v_today_utc - 89)::timestamp,
            v_today_utc::timestamp,
            interval '1 day'
        ) as days(report_date)
        left join (
            select
                (engagement.last_viewed_at at time zone 'UTC')::date as report_date,
                pg_catalog.sum(engagement.view_count)::bigint as view_count
            from public.creator_content_engagement as engagement
            inner join owned_content as content on content.id = engagement.content_id
            where engagement.last_viewed_at >= ((v_today_utc - 89)::timestamp at time zone 'UTC')
              and engagement.last_viewed_at < ((v_today_utc + 1)::timestamp at time zone 'UTC')
            group by (engagement.last_viewed_at at time zone 'UTC')::date
        ) as views on views.report_date = days.report_date
    )
    select pg_catalog.jsonb_build_object(
        'summary', pg_catalog.jsonb_build_object(
            'all_time_views', coalesce((select pg_catalog.sum(total_views)::bigint from owned_content), 0::bigint),
            'all_time_likes', coalesce((select pg_catalog.sum(total_likes)::bigint from owned_content), 0::bigint),
            'completed_downloads', coalesce((select pg_catalog.sum(completed_downloads)::bigint from owned_content), 0::bigint),
            'published_videos', (select pg_catalog.count(*)::bigint from owned_content where content_type = 'video'),
            'published_shorts', (select pg_catalog.count(*)::bigint from owned_content where content_type in ('shot', 'short')),
            'subscribers', (
                select pg_catalog.count(*)::bigint
                from public.creator_subscriptions as subscriptions
                where subscriptions.creator_id = v_creator_id
            )
        ),
        'daily_views', coalesce((
            select pg_catalog.jsonb_agg(
                pg_catalog.jsonb_build_object('date', daily.report_date, 'views', daily.view_count)
                order by daily.report_date
            )
            from daily_series as daily
        ), '[]'::jsonb),
        'content', coalesce((
            select pg_catalog.jsonb_agg(
                pg_catalog.jsonb_build_object(
                    'id', ranked.id,
                    'title', ranked.title,
                    'content_type', ranked.content_type,
                    'category', ranked.category,
                    'created_at', ranked.created_at,
                    'views', ranked.total_views,
                    'likes', ranked.total_likes,
                    'downloads', ranked.completed_downloads,
                    'daily_views', coalesce((
                        select pg_catalog.jsonb_agg(
                            pg_catalog.jsonb_build_object(
                                'date', content_days.report_date,
                                'views', coalesce(content_day_views.view_count, 0)::bigint
                            )
                            order by content_days.report_date
                        )
                        from pg_catalog.generate_series(
                            (v_today_utc - 89)::timestamp,
                            v_today_utc::timestamp,
                            interval '1 day'
                        ) as content_days(report_date)
                        left join (
                            select
                                (engagement.last_viewed_at at time zone 'UTC')::date as report_date,
                                pg_catalog.sum(engagement.view_count)::bigint as view_count
                            from public.creator_content_engagement as engagement
                            where engagement.content_id = ranked.id
                              and engagement.last_viewed_at >= ((v_today_utc - 89)::timestamp at time zone 'UTC')
                              and engagement.last_viewed_at < ((v_today_utc + 1)::timestamp at time zone 'UTC')
                            group by (engagement.last_viewed_at at time zone 'UTC')::date
                        ) as content_day_views on content_day_views.report_date = content_days.report_date
                    ), '[]'::jsonb)
                )
                order by ranked.total_views desc, ranked.created_at desc
            )
            from (
                select *
                from owned_content
                order by total_views desc, created_at desc
                limit 100
            ) as ranked
        ), '[]'::jsonb),
        'tracking_note', 'LinkTube views represent the first tracked view for each signed-in viewer and published content item. Repeat visits by the same viewer are not counted again.'
    );
end;
$function$;

revoke all on function public.get_my_linktube_video_analytics() from public;
revoke all on function public.get_my_linktube_video_analytics() from anon;
grant execute on function public.get_my_linktube_video_analytics() to authenticated;
