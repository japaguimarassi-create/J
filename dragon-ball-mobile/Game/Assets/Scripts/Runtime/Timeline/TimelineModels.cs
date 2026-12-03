using System;
using System.Collections.Generic;

namespace FracturedDestiny.Timeline
{
    [Serializable]
    public sealed class TimelineFlag
    {
        public string key;
        public bool enabled;

        public TimelineFlag() { }

        public TimelineFlag(string flagKey, bool value)
        {
            key = flagKey;
            enabled = value;
        }
    }

    [Serializable]
    public sealed class TimelineEventRecord
    {
        public string eventId;
        public string choiceId;
        public int sequence;
        public long utcTicks;
    }

    [Serializable]
    public sealed class TimelineState
    {
        public int schemaVersion = 1;
        public string timelineId;
        public string continuityId;
        public string parentTimelineId;
        public int nextSequence = 1;
        public List<TimelineFlag> flags = new List<TimelineFlag>();
        public List<TimelineEventRecord> events = new List<TimelineEventRecord>();

        public bool HasFlag(string flagKey)
        {
            if (string.IsNullOrWhiteSpace(flagKey) || flags == null)
                return false;

            for (var i = 0; i < flags.Count; i++)
            {
                var flag = flags[i];
                if (flag != null && flag.enabled && flag.key == flagKey)
                    return true;
            }

            return false;
        }

        public bool HasEvent(string eventId)
        {
            if (string.IsNullOrWhiteSpace(eventId) || events == null)
                return false;

            for (var i = 0; i < events.Count; i++)
            {
                if (events[i] != null && events[i].eventId == eventId)
                    return true;
            }

            return false;
        }
    }

    [Serializable]
    public sealed class TimelineEventDefinition
    {
        public string eventId;
        public List<string> requiredFlags = new List<string>();
        public List<string> clearFlags = new List<string>();
        public List<TimelineFlag> setFlags = new List<TimelineFlag>();
    }

    public sealed class TimelineOperationResult
    {
        public bool Success { get; private set; }
        public string Message { get; private set; }

        private TimelineOperationResult(bool success, string message)
        {
            Success = success;
            Message = message;
        }

        public static TimelineOperationResult Ok(string message)
        {
            return new TimelineOperationResult(true, message);
        }

        public static TimelineOperationResult Fail(string message)
        {
            return new TimelineOperationResult(false, message);
        }
    }
}