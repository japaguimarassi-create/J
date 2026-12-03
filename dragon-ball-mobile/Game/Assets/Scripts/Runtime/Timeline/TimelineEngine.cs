using System;
using System.Collections.Generic;

namespace FracturedDestiny.Timeline
{
    public sealed class TimelineEngine
    {
        public TimelineState State { get; private set; }

        public TimelineEngine(TimelineState initialState)
        {
            if (initialState == null)
                throw new ArgumentNullException(nameof(initialState));
            State = Normalize(initialState);
        }

        public TimelineOperationResult TryApply(TimelineEventDefinition definition, string choiceId)
        {
            if (definition == null)
                return TimelineOperationResult.Fail("Event definition is missing.");
            if (string.IsNullOrWhiteSpace(definition.eventId))
                return TimelineOperationResult.Fail("Event ID is required.");
            if (State.HasEvent(definition.eventId))
                return TimelineOperationResult.Fail("Event already exists in this timeline.");

            if (definition.requiredFlags != null)
            {
                for (var i = 0; i < definition.requiredFlags.Count; i++)
                {
                    var key = definition.requiredFlags[i];
                    if (!State.HasFlag(key))
                        return TimelineOperationResult.Fail("Missing prerequisite flag: " + key);
                }
            }

            if (definition.setFlags != null)
            {
                for (var i = 0; i < definition.setFlags.Count; i++)
                {
                    if (definition.setFlags[i] == null ||
                        string.IsNullOrWhiteSpace(definition.setFlags[i].key))
                        return TimelineOperationResult.Fail("Invalid flag mutation.");
                }
            }

            if (definition.clearFlags != null)
            {
                for (var i = 0; i < definition.clearFlags.Count; i++)
                {
                    if (string.IsNullOrWhiteSpace(definition.clearFlags[i]))
                        return TimelineOperationResult.Fail("Invalid flag to clear.");
                }
            }

            if (definition.clearFlags != null)
                for (var i = 0; i < definition.clearFlags.Count; i++)
                    SetFlag(definition.clearFlags[i], false);

            if (definition.setFlags != null)
                for (var i = 0; i < definition.setFlags.Count; i++)
                    SetFlag(definition.setFlags[i].key, definition.setFlags[i].enabled);

            State.events.Add(new TimelineEventRecord
            {
                eventId = definition.eventId,
                choiceId = choiceId ?? string.Empty,
                sequence = State.nextSequence++,
                utcTicks = DateTime.UtcNow.Ticks
            });

            return TimelineOperationResult.Ok("Event applied.");
        }

        public TimelineState Fork(string newTimelineId, string continuityId)
        {
            if (string.IsNullOrWhiteSpace(newTimelineId))
                throw new ArgumentException("New timeline ID is required.", nameof(newTimelineId));
            if (newTimelineId == State.timelineId)
                throw new ArgumentException("Fork must have a different timeline ID.", nameof(newTimelineId));

            return new TimelineState
            {
                schemaVersion = State.schemaVersion,
                timelineId = newTimelineId,
                continuityId = string.IsNullOrWhiteSpace(continuityId) ? State.continuityId : continuityId,
                parentTimelineId = State.timelineId,
                nextSequence = State.nextSequence,
                flags = CloneFlags(State.flags),
                events = CloneEvents(State.events)
            };
        }

        private void SetFlag(string key, bool enabled)
        {
            for (var i = 0; i < State.flags.Count; i++)
            {
                var flag = State.flags[i];
                if (flag != null && flag.key == key)
                {
                    flag.enabled = enabled;
                    return;
                }
            }
            State.flags.Add(new TimelineFlag(key, enabled));
        }

        private static TimelineState Normalize(TimelineState state)
        {
            if (state.schemaVersion != 1)
                throw new ArgumentException("Unsupported timeline schema.");
            if (string.IsNullOrWhiteSpace(state.timelineId) ||
                string.IsNullOrWhiteSpace(state.continuityId))
                throw new ArgumentException("Timeline and continuity IDs are required.");

            if (state.flags == null)
                state.flags = new List<TimelineFlag>();
            if (state.events == null)
                state.events = new List<TimelineEventRecord>();

            var maxSequence = 0;
            for (var i = 0; i < state.events.Count; i++)
                if (state.events[i] != null && state.events[i].sequence > maxSequence)
                    maxSequence = state.events[i].sequence;

            if (state.nextSequence <= maxSequence)
                state.nextSequence = maxSequence + 1;
            if (state.nextSequence < 1)
                state.nextSequence = 1;
            return state;
        }

        private static List<TimelineFlag> CloneFlags(List<TimelineFlag> source)
        {
            var copy = new List<TimelineFlag>();
            if (source == null)
                return copy;
            for (var i = 0; i < source.Count; i++)
                if (source[i] != null)
                    copy.Add(new TimelineFlag(source[i].key, source[i].enabled));
            return copy;
        }

        private static List<TimelineEventRecord> CloneEvents(List<TimelineEventRecord> source)
        {
            var copy = new List<TimelineEventRecord>();
            if (source == null)
                return copy;
            for (var i = 0; i < source.Count; i++)
            {
                var item = source[i];
                if (item == null)
                    continue;
                copy.Add(new TimelineEventRecord
                {
                    eventId = item.eventId,
                    choiceId = item.choiceId,
                    sequence = item.sequence,
                    utcTicks = item.utcTicks
                });
            }
            return copy;
        }
    }
}